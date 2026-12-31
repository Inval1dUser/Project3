package com.carddraft.draftsim.mycards;

import org.hibernate.dialect.H2Dialect;
import org.hibernate.type.SqlTypes;
import org.hibernate.type.descriptor.jdbc.JdbcType;
import org.hibernate.type.descriptor.jdbc.spi.JdbcTypeRegistry;

/** Match PostgreSQL's native projection types without changing the application query. */
public class MyCardsH2Dialect extends H2Dialect {

    @Override
    public JdbcType resolveSqlTypeDescriptor(String name, int code, int precision, int scale,
                                             JdbcTypeRegistry types) {
        // With a native query H2 otherwise returns byte[] and OffsetDateTime.
        if ("uuid".equalsIgnoreCase(name)) {
            return types.getDescriptor(SqlTypes.UUID);
        }
        if (code == SqlTypes.TIMESTAMP_WITH_TIMEZONE) {
            return types.getDescriptor(SqlTypes.TIMESTAMP_UTC);
        }
        return super.resolveSqlTypeDescriptor(name, code, precision, scale, types);
    }
}
