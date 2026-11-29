package com.blackfriday;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.mysql.MySQLContainer;

//CGLIB프록시 객체 생성 x -> 트랜잭션같은 프록시를 필요로하는 메서드가 없음
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

	@Bean
	@ServiceConnection //connection 정보를 spring에게 알려준다. host port같은 정보를  동적으로 할당한다
	// jdbc url, username, password 같은 정보가 있음
	MySQLContainer mysqlContainer() {
		return new MySQLContainer("mysql:8.4");
	}

	@Bean
	@ServiceConnection(name = "redis")
	GenericContainer<?> redisContainer() {
		return new GenericContainer<>("redis:7.4").withExposedPorts(6379);
	}
}
