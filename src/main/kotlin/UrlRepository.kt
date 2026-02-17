package com.example

import javax.sql.DataSource

data class UrlEntity(
    val shortCode: String,
    val longUrl: String,
    val clickCount: Int = 0,
    val createdAt: String? = null
)

class UrlRepository(private val dataSource: DataSource) {

    fun save(url: UrlEntity) {
        val sql = "INSERT INTO url_mapping (short_code, long_url) VALUES (?, ?)"

        dataSource.connection.use { conn ->
            conn.prepareStatement(sql).use { statement ->
                statement.setString(1, url.shortCode)
                statement.setString(2, url.longUrl)
                statement.executeUpdate()
            }
        }
    }

    fun findByCode(code: String): String? {
        val sql = "SELECT long_url FROM url_mapping WHERE short_code = ?"

        return dataSource.connection.use { conn ->
            conn.prepareStatement(sql).use { statement ->
                statement.setString(1, code)
                statement.executeQuery().use { resultSet ->
                    if (resultSet.next()) {
                        resultSet.getString("long_url")
                    } else {
                        null
                    }
                }
            }
        }
    }

    fun findByLongUrl(longUrl: String): String? {
        val sql = "SELECT short_code FROM url_mapping WHERE long_url = ?"

        return dataSource.connection.use { conn ->
            conn.prepareStatement(sql).use { statement ->
                statement.setString(1, longUrl)
                statement.executeQuery().use { resultSet ->
                    if (resultSet.next()) {
                        resultSet.getString("short_code")
                    } else {
                        null
                    }
                }
            }
        }
    }

    fun codeExists(code: String): Boolean {
        val sql = "SELECT 1 FROM url_mapping WHERE short_code = ?"

        return dataSource.connection.use { conn ->
            conn.prepareStatement(sql).use { statement ->
                statement.setString(1, code)
                statement.executeQuery().use { it.next() }
            }
        }
    }

    fun incrementClickCount(code: String) {
        val sql = "UPDATE url_mapping SET click_count = click_count + 1 WHERE short_code = ?"

        dataSource.connection.use { conn ->
            conn.prepareStatement(sql).use { statement ->
                statement.setString(1, code)
                statement.executeUpdate()
            }
        }
    }

    fun getStats(code: String): UrlEntity? {
        val sql = "SELECT short_code, long_url, click_count, created_at FROM url_mapping WHERE short_code = ?"

        return dataSource.connection.use { conn ->
            conn.prepareStatement(sql).use { statement ->
                statement.setString(1, code)
                statement.executeQuery().use { resultSet ->
                    if (resultSet.next()) {
                        UrlEntity(
                            shortCode = resultSet.getString("short_code"),
                            longUrl = resultSet.getString("long_url"),
                            clickCount = resultSet.getInt("click_count"),
                            createdAt = resultSet.getString("created_at")
                        )
                    } else {
                        null
                    }
                }
            }
        }
    }
}