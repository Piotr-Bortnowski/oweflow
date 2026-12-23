package com.oweflow;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

@IntegrationTest
@Transactional
class UsersTableTest {

	@Autowired
	private JdbcClient jdbc;

	@Test
	void generatesIdAndCreationTime() {
		insertUser("anna@example.com");

		var row = jdbc.sql("select id, created_at from users where email = 'anna@example.com'")
				.query().singleRow();

		assertThat(row.get("id")).isNotNull();
		assertThat(row.get("created_at")).isNotNull();
	}

	@Test
	void rejectsSameEmailInDifferentCase() {
		insertUser("anna@example.com");

		assertThatThrownBy(() -> insertUser("Anna@Example.com"))
				.isInstanceOf(DuplicateKeyException.class);
	}

	private void insertUser(String email) {
		jdbc.sql("insert into users (email, password_hash, display_name) values (?, 'hash', 'Anna')")
				.param(email)
				.update();
	}

}
