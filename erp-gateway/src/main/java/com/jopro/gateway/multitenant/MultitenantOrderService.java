package com.jopro.gateway.multitenant;

import com.jopro.gateway.tenant.TenantContext;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class MultitenantOrderService {

    private final DataSource multitenantDataSource;

    public MultitenantOrderService(@Qualifier("multitenantDataSource") DataSource multitenantDataSource) {
        this.multitenantDataSource = multitenantDataSource;
    }

    public UUID createOrder(BigDecimal amount) throws Exception {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new IllegalStateException("No tenant in context");
        }

        try (Connection connection = multitenantDataSource.getConnection()) {
            connection.setAutoCommit(false);
            setTenant(connection, tenantId);
            UUID orderId;
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO orders (tenant_id, amount) VALUES (?, ?) RETURNING id"
            )) {
                statement.setObject(1, tenantId);
                statement.setBigDecimal(2, amount);
                try (ResultSet resultSet = statement.executeQuery()) {
                    resultSet.next();
                    orderId = resultSet.getObject(1, UUID.class);
                }
            }
            connection.commit();
            return orderId;
        }
    }

    public List<UUID> listOrderIds() throws Exception {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new IllegalStateException("No tenant in context");
        }

        List<UUID> orderIds = new ArrayList<>();
        try (Connection connection = multitenantDataSource.getConnection()) {
            setTenant(connection, tenantId);
            try (PreparedStatement statement = connection.prepareStatement("SELECT id FROM orders");
                 ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    orderIds.add(resultSet.getObject(1, UUID.class));
                }
            }
        }
        return orderIds;
    }

    private void setTenant(Connection connection, UUID tenantId) throws Exception {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT set_config('app.current_tenant_id', ?, false)"
        )) {
            statement.setString(1, tenantId.toString());
            statement.execute();
        }
    }
}
