package bes.tcc.no_validation_api.repository;

import bes.tcc.no_validation_api.dto.MyObject;
import bes.tcc.no_validation_api.exception.AccessNotAllowedException;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class BaseObjectRepository {
	private final JdbcTemplate jdbcTemplate;

	public BaseObjectRepository(DataSource dataSource) {
		this.jdbcTemplate = new JdbcTemplate(dataSource);
	}

	public Optional<MyObject> findByPlacaVisibleToUser(String placa, String username) {
		List<MyObject> objects = jdbcTemplate.query(
				connection -> {
					PreparedStatement statement =
							connection.prepareStatement("SELECT id, placa, modelo, cor FROM veiculo WHERE placa = ?");
					statement.setString(1, placa);
					return statement;
				},
				(resultSet, rowNumber) -> new MyObject(
						resultSet.getLong("id"),
						resultSet.getString("placa"),
						resultSet.getString("modelo"),
						resultSet.getString("cor")));
		Optional<MyObject> object = objects.stream().findFirst();
		if (object.isEmpty()) {
			return object;
		}

		Long userId = jdbcTemplate.query(
				connection -> {
					PreparedStatement statement =
							connection.prepareStatement("SELECT id FROM app_users WHERE username = ?");
					statement.setString(1, username);
					return statement;
				},
				(resultSet, rowNumber) -> resultSet.getLong("id"))
				.stream()
				.findFirst()
				.orElseThrow(AccessNotAllowedException::new);

		if (!hasPermission(userId, "READ")) {
			throw new AccessNotAllowedException();
		}
		return object;
	}

	private boolean hasPermission(long userId, String action) {
		List<Boolean> access = jdbcTemplate.query(
				connection -> {
					PreparedStatement statement =
							connection.prepareStatement("""
									SELECT EXISTS (
										SELECT 1
										FROM resource_permissions
										WHERE user_id = ?
										  AND permission = ?
									)
									""");
					statement.setLong(1, userId);
					statement.setString(2, action);
					return statement;
				},
				(resultSet, rowNumber) -> resultSet.getBoolean(1));
		return access.stream().findFirst().orElse(false);
	}
}
