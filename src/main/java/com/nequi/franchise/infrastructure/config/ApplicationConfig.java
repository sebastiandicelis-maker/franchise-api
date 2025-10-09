package com.nequi.franchise.infrastructure.config;

import com.mongodb.reactivestreams.client.MongoClient;
import com.mongodb.reactivestreams.client.MongoClients;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.AbstractReactiveMongoConfiguration;
import org.springframework.data.mongodb.repository.config.EnableReactiveMongoRepositories;

@Configuration
@EnableReactiveMongoRepositories(basePackages = "com.nequi.franchise.infrastructure.repository")
public class ApplicationConfig extends AbstractReactiveMongoConfiguration {

	@Value("${spring.data.mongodb.database:franchise_db}")
	private String databaseName;

	@Value("${spring.data.mongodb.uri:mongodb://localhost:27017/franchise_db}")
	private String mongoUri;

	@Override
	protected String getDatabaseName() {
		return databaseName;
	}

	@Bean
	@Override
	public MongoClient reactiveMongoClient() {
		return MongoClients.create(mongoUri);
	}
}
