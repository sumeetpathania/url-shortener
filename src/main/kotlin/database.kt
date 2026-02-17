package com.example

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.ktor.server.application.*
import javax.sql.DataSource

fun Application.configureDatabases(): UrlRepository {
    val config = environment.config

    val dataSource = createDataSource(
        url = System.getenv("DB_URL") ?: config.property("db.url").getString(),
        user = System.getenv("DB_USER") ?: config.property("db.user").getString(),
        password = System.getenv("DB_PASSWORD") ?: config.property("db.password").getString()
    )

    // Auto-provision table
    dataSource.connection.use { conn ->
        conn.createStatement().execute("""
            CREATE TABLE IF NOT EXISTS url_mapping (
                id BIGSERIAL PRIMARY KEY,
                short_code VARCHAR(10) UNIQUE NOT NULL,
                long_url TEXT NOT NULL,
                click_count INTEGER DEFAULT 0,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """.trimIndent())
    }

    log.info("Database connected with HikariCP connection pool")
    return UrlRepository(dataSource)
}

fun createDataSource(url: String, user: String, password: String): DataSource {
    val config = HikariConfig().apply {
        jdbcUrl = url
        username = user
        this.password = password
        maximumPoolSize = 10
        minimumIdle = 2
        idleTimeout = 60000
        connectionTimeout = 10000
        maxLifetime = 600000
        driverClassName = "org.postgresql.Driver"
    }
    return HikariDataSource(config)
}