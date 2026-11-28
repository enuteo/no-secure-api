package bes.tcc.no_roles_api.repository;

import bes.tcc.no_roles_api.dto.MyObject;
import bes.tcc.no_roles_api.exception.AccessNotAllowedException;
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

	public Optional<MyObject> findByIdVisibleToUser(long id, String username) {
		List<MyObject> objects = jdbcTemplate.query(
				connection -> {
					PreparedStatement statement =
							connection.prepareStatement("SELECT id, name FROM base_objects WHERE id = ?");
					statement.setLong(1, id);
					return statement;
				},
				(resultSet, rowNumber) -> new MyObject(resultSet.getLong("id"), resultSet.getString("name")));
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

		if (!hasAccess("base_objects", id, userId)) {
			throw new AccessNotAllowedException();
		}
		return object;
	}

	private boolean hasAccess(String tableName, long resourceId, long userId) {
		List<Boolean> access = jdbcTemplate.query(
				connection -> {
					PreparedStatement statement =
							connection.prepareStatement("""
									SELECT EXISTS (
										SELECT 1
										FROM resource_permissions
										WHERE table_name = ?
										  AND resource_id = ?
										  AND user_id = ?
									)
									""");
					statement.setString(1, tableName);
					statement.setLong(2, resourceId);
					statement.setLong(3, userId);
					return statement;
				},
				(resultSet, rowNumber) -> resultSet.getBoolean(1));
		return access.stream().findFirst().orElse(false);
	}
}
