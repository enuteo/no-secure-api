package bes.tcc.no_roles_no_validation_api.repository;

import bes.tcc.no_roles_no_validation_api.dto.MyObject;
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

	public Optional<MyObject> findByPlaca(String placa) {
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
		return objects.stream().findFirst();
	}
}
