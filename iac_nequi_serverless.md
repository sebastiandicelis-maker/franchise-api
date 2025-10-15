# Repo Estructure 
```
serverless-ecs-apigw/
├─ docker/
│  └─ Dockerfile
├─ serverless.yml
└─ scripts/
   ├─ ecr-login-and-push.sh
   └─ deploy.sh
```

---

## docker/Dockerfile (Java JAR → container compatible con Podman)

```Dockerfile
services:
  franchise-api:
    image: eclipse-temurin:17-jre
    container_name: franchise-api
    ports:
      - "8080:8080"
    volumes:
      - ./build/libs/franchise-service-project-0.0.1-SNAPSHOT.jar:/app/app.jar
    working_dir: /app
    command: ["java", "-jar", "app.jar"]
```

---

## scripts/ecr-login-and-push.sh
```bash
#!/usr/bin/env bash
set -euo pipefail

: "${AWS_REGION:us-east-1}"
: "${AWS_ACCOUNT_ID:945337295452}"
: "${IMAGE_NAME:=franchises-api}"
: "${IMAGE_TAG:=1.0.0}"

ECR_URI="$AWS_ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com/$IMAGE_NAME"

# Crea el repo si no existe
aws ecr describe-repositories --repository-names "$IMAGE_NAME" --region "$AWS_REGION" >/dev/null 2>&1 || \
aws ecr create-repository --repository-name "$IMAGE_NAME" --image-scanning-configuration scanOnPush=true --region "$AWS_REGION"

# Login a ECR
aws ecr get-login-password --region "$AWS_REGION" | podman login --username AWS --password-stdin "$AWS_ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com"

# Build & push
podman build -t "$IMAGE_NAME:$IMAGE_TAG" -f docker/Dockerfile .
podman tag "$IMAGE_NAME:$IMAGE_TAG" "$ECR_URI:$IMAGE_TAG"
podman push "$ECR_URI:$IMAGE_TAG"

echo "IMAGE_URI=$ECR_URI:$IMAGE_TAG"
```

---

## scripts/deploy.sh
```bash
#!/usr/bin/env bash
set -euo pipefail

: "${AWS_REGION:us-east-1}"
: "${STAGE:=dev}"
: "${NAME:=franchises}"
: "${ACCOUNT_ID:945337295452}"
: "${IMAGE_TAG:=1.0.0}"
: "${IMAGE_NAME:=franchises-api}"

IMAGE_URI="$ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com/$IMAGE_NAME:$IMAGE_TAG"

# Sube la imagen antes de desplegar (opcional si ya está subida)
# ./scripts/ecr-login-and-push.sh

sls deploy \
  --stage "$STAGE" \
  --region "$AWS_REGION" \
  --param="name=$NAME" \
  --param="accountId=$ACCOUNT_ID" \
  --param="imageUri=$IMAGE_URI"
```

---

## serverless.yml (Framework v3)

```yaml
service: franchises-ecs
frameworkVersion: '3'

provider:
  name: aws
  runtime: nodejs20.x # (no se usa para ECS, pero provider requiere un runtime)
  region: ${opt:region, 'us-east-1'}
  stage: ${opt:stage, 'dev'}
  deploymentBucket:
    blockPublicAccess: true
  logs:
    restApi: true
    httpApi: true

params:
  default:
    name: ${opt:name, 'franchises'}
    accountId: ${opt:accountId, '123456789012'}
    imageUri: ${opt:imageUri, '${param:accountId}.dkr.ecr.${aws:region}.amazonaws.com/franchises-api:1.0.0'}
    vpcCidr: 10.20.0.0/16
    publicSubnets:
      - 10.20.0.0/24
      - 10.20.1.0/24
    privateSubnets:
      - 10.20.10.0/24
      - 10.20.11.0/24
    containerPort: 8080
    cpu: 512
    memory: 1024
    healthPath: /actuator/health

package:
  patterns:
    - '!**'
    - 'serverless.yml'
    - 'docker/**'
    - 'scripts/**'

plugins: []

resources:
  Conditions:
    CreateNAT: true

  Resources:
    # VPC
    VPC:
      Type: AWS::EC2::VPC
      Properties:
        CidrBlock: ${param:vpcCidr}
        EnableDnsSupport: true
        EnableDnsHostnames: true
        Tags: [{ Key: Name, Value: ${param:name}-vpc }]

    InternetGateway:
      Type: AWS::EC2::InternetGateway
      Properties:
        Tags: [{ Key: Name, Value: ${param:name}-igw }]

    VPCGatewayAttachment:
      Type: AWS::EC2::VPCGatewayAttachment
      Properties:
        InternetGatewayId: !Ref InternetGateway
        VpcId: !Ref VPC

    PublicSubnetA:
      Type: AWS::EC2::Subnet
      Properties:
        VpcId: !Ref VPC
        CidrBlock: ${param:publicSubnets.0}
        MapPublicIpOnLaunch: true
        AvailabilityZone: !Select [0, !GetAZs '']
        Tags: [{ Key: Name, Value: ${param:name}-public-a }]

    PublicSubnetB:
      Type: AWS::EC2::Subnet
      Properties:
        VpcId: !Ref VPC
        CidrBlock: ${param:publicSubnets.1}
        MapPublicIpOnLaunch: true
        AvailabilityZone: !Select [1, !GetAZs '']
        Tags: [{ Key: Name, Value: ${param:name}-public-b }]

    PrivateSubnetA:
      Type: AWS::EC2::Subnet
      Properties:
        VpcId: !Ref VPC
        CidrBlock: ${param:privateSubnets.0}
        AvailabilityZone: !Select [0, !GetAZs '']
        Tags: [{ Key: Name, Value: ${param:name}-private-a }]

    PrivateSubnetB:
      Type: AWS::EC2::Subnet
      Properties:
        VpcId: !Ref VPC
        CidrBlock: ${param:privateSubnets.1}
        AvailabilityZone: !Select [1, !GetAZs '']
        Tags: [{ Key: Name, Value: ${param:name}-private-b }]

    PublicRouteTable:
      Type: AWS::EC2::RouteTable
      Properties:
        VpcId: !Ref VPC
        Tags: [{ Key: Name, Value: ${param:name}-rt-public }]

    PublicRoute:
      Type: AWS::EC2::Route
      Properties:
        RouteTableId: !Ref PublicRouteTable
        DestinationCidrBlock: 0.0.0.0/0
        GatewayId: !Ref InternetGateway

    PublicAssocA:
      Type: AWS::EC2::SubnetRouteTableAssociation
      Properties:
        RouteTableId: !Ref PublicRouteTable
        SubnetId: !Ref PublicSubnetA

    PublicAssocB:
      Type: AWS::EC2::SubnetRouteTableAssociation
      Properties:
        RouteTableId: !Ref PublicRouteTable
        SubnetId: !Ref PublicSubnetB

    # NAT (opcional). Para simplificar costos, puedes omitirlo si tu app no necesita salida a Internet
    EIPA:
      Type: AWS::EC2::EIP
      Condition: CreateNAT
      Properties:
        Domain: vpc
    NatGateway:
      Type: AWS::EC2::NatGateway
      Condition: CreateNAT
      Properties:
        AllocationId: !GetAtt EIPA.AllocationId
        SubnetId: !Ref PublicSubnetA
        Tags: [{ Key: Name, Value: ${param:name}-nat }]

    PrivateRouteTable:
      Type: AWS::EC2::RouteTable
      Condition: CreateNAT
      Properties:
        VpcId: !Ref VPC
        Tags: [{ Key: Name, Value: ${param:name}-rt-private }]

    PrivateDefaultRoute:
      Type: AWS::EC2::Route
      Condition: CreateNAT
      Properties:
        RouteTableId: !Ref PrivateRouteTable
        DestinationCidrBlock: 0.0.0.0/0
        NatGatewayId: !Ref NatGateway

    PrivateAssocA:
      Type: AWS::EC2::SubnetRouteTableAssociation
      Properties:
        RouteTableId: !If [CreateNAT, !Ref PrivateRouteTable, !Ref PublicRouteTable]
        SubnetId: !Ref PrivateSubnetA

    PrivateAssocB:
      Type: AWS::EC2::SubnetRouteTableAssociation
      Properties:
        RouteTableId: !If [CreateNAT, !Ref PrivateRouteTable, !Ref PublicRouteTable]
        SubnetId: !Ref PrivateSubnetB

    # SGs
    ALBSG:
      Type: AWS::EC2::SecurityGroup
      Properties:
        GroupDescription: ALB SG
        VpcId: !Ref VPC
        SecurityGroupIngress:
          - IpProtocol: tcp
            FromPort: 80
            ToPort: 80
            CidrIp: 0.0.0.0/0
        SecurityGroupEgress:
          - IpProtocol: -1
            FromPort: 0
            ToPort: 0
            CidrIp: 0.0.0.0/0
        Tags: [{ Key: Name, Value: ${param:name}-alb-sg }]

    ECSServiceSG:
      Type: AWS::EC2::SecurityGroup
      Properties:
        GroupDescription: Allow ALB -> ECS
        VpcId: !Ref VPC
        SecurityGroupIngress:
          - IpProtocol: tcp
            FromPort: ${param:containerPort}
            ToPort: ${param:containerPort}
            SourceSecurityGroupId: !Ref ALBSG
        SecurityGroupEgress:
          - IpProtocol: -1
            FromPort: 0
            ToPort: 0
            CidrIp: 0.0.0.0/0
        Tags: [{ Key: Name, Value: ${param:name}-ecs-sg }]

    # ALB + TG + Listener
    ALB:
      Type: AWS::ElasticLoadBalancingV2::LoadBalancer
      Properties:
        Name: ${param:name}-alb
        Scheme: internet-facing
        Type: application
        SecurityGroups: [!Ref ALBSG]
        Subnets: [!Ref PublicSubnetA, !Ref PublicSubnetB]

    TargetGroup:
      Type: AWS::ElasticLoadBalancingV2::TargetGroup
      Properties:
        Name: ${param:name}-tg
        TargetType: ip
        Port: ${param:containerPort}
        Protocol: HTTP
        VpcId: !Ref VPC
        HealthCheckPath: ${param:healthPath}
        Matcher:
          HttpCode: '200-399'

    HttpListener:
      Type: AWS::ElasticLoadBalancingV2::Listener
      Properties:
        LoadBalancerArn: !Ref ALB
        Port: 80
        Protocol: HTTP
        DefaultActions:
          - Type: forward
            TargetGroupArn: !Ref TargetGroup

    # ECS Cluster/Task/Service
    ECSCluster:
      Type: AWS::ECS::Cluster
      Properties:
        ClusterName: ${param:name}-cluster

    TaskExecRole:
      Type: AWS::IAM::Role
      Properties:
        AssumeRolePolicyDocument:
          Version: '2012-10-17'
          Statement:
            - Effect: Allow
              Principal:
                Service: ecs-tasks.amazonaws.com
              Action: sts:AssumeRole
        ManagedPolicyArns:
          - arn:aws:iam::aws:policy/service-role/AmazonECSTaskExecutionRolePolicy
        RoleName: ${param:name}-task-exec

    TaskRole:
      Type: AWS::IAM::Role
      Properties:
        AssumeRolePolicyDocument:
          Version: '2012-10-17'
          Statement:
            - Effect: Allow
              Principal:
                Service: ecs-tasks.amazonaws.com
              Action: sts:AssumeRole
        RoleName: ${param:name}-task-role

    AppLogGroup:
      Type: AWS::Logs::LogGroup
      Properties:
        LogGroupName: !Sub "/ecs/${param:name}"
        RetentionInDays: 14

    TaskDefinition:
      Type: AWS::ECS::TaskDefinition
      Properties:
        Family: ${param:name}-td
        Cpu: ${param:cpu}
        Memory: ${param:memory}
        NetworkMode: awsvpc
        RequiresCompatibilities: [FARGATE]
        ExecutionRoleArn: !GetAtt TaskExecRole.Arn
        TaskRoleArn: !GetAtt TaskRole.Arn
        ContainerDefinitions:
          - Name: ${param:name}
            Image: ${param:imageUri}
            Essential: true
            PortMappings:
              - ContainerPort: ${param:containerPort}
                HostPort: ${param:containerPort}
                Protocol: tcp
            LogConfiguration:
              LogDriver: awslogs
              Options:
                awslogs-group: !Ref AppLogGroup
                awslogs-region: ${aws:region}
                awslogs-stream-prefix: ${param:name}
            HealthCheck:
              Command: ["CMD-SHELL", !Sub "curl -f http://localhost:${param:containerPort}${param:healthPath} || exit 1"]
              Interval: 30
              Timeout: 5
              Retries: 3
              StartPeriod: 20

    ECSService:
      Type: AWS::ECS::Service
      DependsOn: HttpListener
      Properties:
        ServiceName: ${param:name}-svc
        Cluster: !Ref ECSCluster
        TaskDefinition: !Ref TaskDefinition
        LaunchType: FARGATE
        DesiredCount: 1
        NetworkConfiguration:
          AwsvpcConfiguration:
            AssignPublicIp: DISABLED
            SecurityGroups: [!Ref ECSServiceSG]
            Subnets: [!Ref PrivateSubnetA, !Ref PrivateSubnetB]
        LoadBalancers:
          - TargetGroupArn: !Ref TargetGroup
            ContainerName: ${param:name}
            ContainerPort: ${param:containerPort}

    HttpApi:
      Type: AWS::ApiGatewayV2::Api
      Properties:
        Name: ${param:name}-http-api
        ProtocolType: HTTP

    VpcLink:
      Type: AWS::ApiGatewayV2::VpcLink
      Properties:
        Name: ${param:name}-vpc-link
        SubnetIds: [!Ref PrivateSubnetA, !Ref PrivateSubnetB]
        SecurityGroupIds: [!Ref ALBSG]

    AlbIntegration:
      Type: AWS::ApiGatewayV2::Integration
      Properties:
        ApiId: !Ref HttpApi
        IntegrationType: HTTP_PROXY
        ConnectionType: VPC_LINK
        ConnectionId: !Ref VpcLink
        IntegrationMethod: ANY
        IntegrationUri: !Ref HttpListener 
        PayloadFormatVersion: '1.0'
        TimeoutInMillis: 29000

    # Ruotess
    RoutePostFranchises:
      Type: AWS::ApiGatewayV2::Route
      Properties:
        ApiId: !Ref HttpApi
        RouteKey: 'POST /api/v1/franchises'
        Target: !Join ['/', ['integrations', !Ref AlbIntegration]]

    RoutePutFranchiseName:
      Type: AWS::ApiGatewayV2::Route
      Properties:
        ApiId: !Ref HttpApi
        RouteKey: 'PUT /api/v1/franchises/{franchiseId}/name'
        Target: !Join ['/', ['integrations', !Ref AlbIntegration]]

    RouteGetTopStock:
      Type: AWS::ApiGatewayV2::Route
      Properties:
        ApiId: !Ref HttpApi
        RouteKey: 'GET /api/v1/franchises/{franchiseId}/top-stock-products'
        Target: !Join ['/', ['integrations', !Ref AlbIntegration]]

    RoutePostBranch:
      Type: AWS::ApiGatewayV2::Route
      Properties:
        ApiId: !Ref HttpApi
        RouteKey: 'POST /api/v1/franchises/{franchiseId}/branches'
        Target: !Join ['/', ['integrations', !Ref AlbIntegration]]

    RouteGetBranch:
      Type: AWS::ApiGatewayV2::Route
      Properties:
        ApiId: !Ref HttpApi
        RouteKey: 'GET /api/v1/branches/{branchId}'
        Target: !Join ['/', ['integrations', !Ref AlbIntegration]]

    RoutePutBranchName:
      Type: AWS::ApiGatewayV2::Route
      Properties:
        ApiId: !Ref HttpApi
        RouteKey: 'PUT /api/v1/franchises/{franchiseId}/branches/{branchId}/name'
        Target: !Join ['/', ['integrations', !Ref AlbIntegration]]

    RoutePostProducts:
      Type: AWS::ApiGatewayV2::Route
      Properties:
        ApiId: !Ref HttpApi
        RouteKey: 'POST /api/v1/branches/{branchId}/products'
        Target: !Join ['/', ['integrations', !Ref AlbIntegration]]

    RouteDeleteProduct:
      Type: AWS::ApiGatewayV2::Route
      Properties:
        ApiId: !Ref HttpApi
        RouteKey: 'DELETE /api/v1/branches/{branchId}/products/{productId}'
        Target: !Join ['/', ['integrations', !Ref AlbIntegration]]

    RoutePutStock:
      Type: AWS::ApiGatewayV2::Route
      Properties:
        ApiId: !Ref HttpApi
        RouteKey: 'PUT /api/v1/products/{productId}/stock'
        Target: !Join ['/', ['integrations', !Ref AlbIntegration]]

    RoutePutProductName:
      Type: AWS::ApiGatewayV2::Route
      Properties:
        ApiId: !Ref HttpApi
        RouteKey: 'PUT /api/v1/products/{productId}/name'
        Target: !Join ['/', ['integrations', !Ref AlbIntegration]]

    RouteGetProduct:
      Type: AWS::ApiGatewayV2::Route
      Properties:
        ApiId: !Ref HttpApi
        RouteKey: 'GET /api/v1/products/{productId}'
        Target: !Join ['/', ['integrations', !Ref AlbIntegration]]

    RouteHealth:
      Type: AWS::ApiGatewayV2::Route
      Properties:
        ApiId: !Ref HttpApi
        RouteKey: 'GET /actuator/health'
        Target: !Join ['/', ['integrations', !Ref AlbIntegration]]

    StageDefault:
      Type: AWS::ApiGatewayV2::Stage
      Properties:
        ApiId: !Ref HttpApi
        StageName: '$default'
        AutoDeploy: true

  Outputs:
    ALBDNS:
      Value: !GetAtt ALB.DNSName
      Export:
        Name: !Sub "${AWS::StackName}:ALBDNS"
    HttpApiEndpoint:
      Value: !GetAtt HttpApi.ApiEndpoint
      Export:
        Name: !Sub "${AWS::StackName}:HttpApiEndpoint"
```

---

Steps for Usage
Upload your image to ECR with Podman: ./scripts/ecr-login-and-push.sh 

Deploy the stack:
```bash```
export AWS_REGION=us-east-1
export ACCOUNT_ID=123456789012
export IMAGE_TAG=1.0.0
export STAGE=dev

./scripts/deploy.sh

Test:


Via API Gateway: <HttpApiEndpoint>/actuator/health