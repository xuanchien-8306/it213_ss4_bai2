6. Phân tích hai phương án

Đây là phần rất quan trọng để đưa vào README.md.

Phương án 1 — LLM → JPA Entity trực tiếp
LLM
↓
BeanOutputConverter
↓
IncidentReport
↓
JPA/Hibernate
↓
Database
Ưu điểm
Ít class hơn.
Ít code mapping.
Luồng xử lý ngắn.
Có thể triển khai nhanh với prototype nhỏ.
Nhược điểm

Đây là điểm khiến phương án này không phù hợp với Defensive Programming.

1. LLM có thể tác động trực tiếp vào persistence model

Entity đại diện cho database:

@Entity
public class IncidentReport

Trong khi dữ liệu từ LLM là dữ liệu không hoàn toàn đáng tin cậy.

Cho AI ghi trực tiếp vào Entity tạo ra coupling:

AI output
↕
Persistence model
2. ID không nên do AI kiểm soát

Entity có:

@Id
@GeneratedValue
private Long id;

Đây là dữ liệu thuộc trách nhiệm của database.

Nếu dùng Entity trực tiếp cho BeanOutputConverter, schema AI có thể vô tình chứa các trường persistence như:

id

Điều này không cần thiết và làm tăng attack/data-integrity surface.

3. Entity có các ràng buộc database

Ví dụ:

@Column(nullable = false)
private String description;

LLM có thể trả:

{
"description": null
}

Bean converter có thể tạo Entity, nhưng lỗi có thể chỉ xuất hiện khi persist:

Entity
↓
Hibernate
↓
INSERT
↓
Database constraint violation

Trong khi với DTO, ta có thể phát hiện lỗi trước khi Entity được tạo.

4. Entity có lifecycle của Hibernate

Entity chịu ảnh hưởng của:

Persistence Context.
Dirty Checking.
Proxy.
Lazy Loading.
Transaction.
ID generation.
Mapping database.

Trong khi dữ liệu AI chỉ cần một cấu trúc trung gian đơn giản.

Do đó dùng Entity làm DTO làm tăng coupling không cần thiết.

7. Phương án 2 — DTO trung gian
   LLM
   ↓
   BeanOutputConverter
   ↓
   IncidentExtraction
   ↓
   Validation
   ↓
   Mapping
   ↓
   IncidentReport
   ↓
   JPA
   ↓
   Database
   Ưu điểm

Tách biệt trách nhiệm.

IncidentExtraction:

Đại diện cho dữ liệu AI bóc tách.

IncidentReport:

Đại diện cho dữ liệu persistent trong database.

Hai lớp có trách nhiệm khác nhau.

Defensive Programming

Có thể kiểm tra:

if (extraction == null)

hoặc:

if (isBlank(extraction.description()))

trước khi tạo Entity.

Thậm chí có thể kiểm tra nghiệp vụ:

if (!isValidSeverity(extraction.severity())) {
throw new IllegalArgumentException(...);
}

Như vậy dữ liệu không hợp lệ bị chặn trước persistence layer.

Bảo vệ ID

DTO không có:

Long id

nên AI không thể cung cấp ID cho Entity.

Database chịu trách nhiệm:

@GeneratedValue(strategy = GenerationType.IDENTITY)
Giảm coupling

Có thể thay đổi Entity:

IncidentReport

mà không bắt buộc thay đổi schema output của LLM.

Ngược lại, có thể thay đổi prompt/LLM output mà không làm persistence model phụ thuộc trực tiếp vào AI.

8. Kết luận lựa chọn

Phương án 2 — sử dụng IncidentExtraction Record DTO làm lớp trung gian — là lựa chọn tối ưu.

Lý do:

LLM Output
↓
DTO
↓
Validation
↓
Mapping
↓
Entity
↓
Database

tạo ra ranh giới rõ ràng giữa:

Dữ liệu không đáng tin cậy từ AI.
Logic nghiệp vụ.
Persistence layer.

Đây là cách tiếp cận phù hợp hơn với Defensive Programming, Separation of Concerns, Encapsulation và kiến trúc loosely coupled.

## Minh chứng chạy
2026-08-17T15:34:39.700+07:00  INFO 13932 --- [bai2] [  restartedMain] com.bai2.Bai2Application                 : Starting Bai2Application using Java 21.0.11 with PID 13932 (C:\Users\Admin\Documents\it213\SS4\bai2\build\classes\java\main started by Admin in C:\Users\Admin\Documents\it213\SS4\bai2)
2026-08-17T15:34:39.703+07:00  INFO 13932 --- [bai2] [  restartedMain] com.bai2.Bai2Application                 : No active profile set, falling back to 1 default profile: "default"
2026-08-17T15:34:39.755+07:00  INFO 13932 --- [bai2] [  restartedMain] .e.DevToolsPropertyDefaultsPostProcessor : Devtools property defaults active! Set 'spring.devtools.add-properties' to 'false' to disable
2026-08-17T15:34:39.755+07:00  INFO 13932 --- [bai2] [  restartedMain] .e.DevToolsPropertyDefaultsPostProcessor : For additional web related logging consider setting the 'logging.level.web' property to 'DEBUG'
2026-08-17T15:34:40.451+07:00  INFO 13932 --- [bai2] [  restartedMain] .s.d.r.c.RepositoryConfigurationDelegate : Bootstrapping Spring Data JPA repositories in DEFAULT mode.
2026-08-17T15:34:40.477+07:00  INFO 13932 --- [bai2] [  restartedMain] .s.d.r.c.RepositoryConfigurationDelegate : Finished Spring Data repository scanning in 12 ms. Found 0 JPA repository interfaces.
2026-08-17T15:34:41.014+07:00  INFO 13932 --- [bai2] [  restartedMain] o.s.boot.tomcat.TomcatWebServer          : Tomcat initialized with port 8080 (http)
2026-08-17T15:34:41.032+07:00  INFO 13932 --- [bai2] [  restartedMain] o.apache.catalina.core.StandardService   : Starting service [Tomcat]
2026-08-17T15:34:41.032+07:00  INFO 13932 --- [bai2] [  restartedMain] o.apache.catalina.core.StandardEngine    : Starting Servlet engine: [Apache Tomcat/11.0.22]
2026-08-17T15:34:41.077+07:00  INFO 13932 --- [bai2] [  restartedMain] b.w.c.s.WebApplicationContextInitializer : Root WebApplicationContext: initialization completed in 1321 ms
2026-08-17T15:34:41.299+07:00  INFO 13932 --- [bai2] [  restartedMain] org.hibernate.orm.jpa                    : HHH008540: Processing PersistenceUnitInfo [name: default]
2026-08-17T15:34:41.357+07:00  INFO 13932 --- [bai2] [  restartedMain] org.hibernate.orm.core                   : HHH000001: Hibernate ORM core version 7.4.1.Final
2026-08-17T15:34:41.865+07:00  INFO 13932 --- [bai2] [  restartedMain] o.s.o.j.p.SpringPersistenceUnitInfo      : No LoadTimeWeaver setup: ignoring JPA class transformer
2026-08-17T15:34:41.902+07:00  INFO 13932 --- [bai2] [  restartedMain] com.zaxxer.hikari.HikariDataSource       : HikariPool-1 - Starting...
2026-08-17T15:34:42.054+07:00  INFO 13932 --- [bai2] [  restartedMain] com.zaxxer.hikari.pool.HikariPool        : HikariPool-1 - Added connection com.mysql.cj.jdbc.ConnectionImpl@28a030c1
2026-08-17T15:34:42.056+07:00  INFO 13932 --- [bai2] [  restartedMain] com.zaxxer.hikari.HikariDataSource       : HikariPool-1 - Start completed.
2026-08-17T15:34:42.147+07:00  INFO 13932 --- [bai2] [  restartedMain] org.hibernate.orm.connections.pooling    : HHH10001005: Database info:
Database JDBC URL [jdbc:mysql://localhost:3306/bai2?useSSL=false&serverTimezone=Asia/Ho_Chi_Minh]
Database driver: MySQL Connector/J
Database dialect: MySQLDialect
Database version: 8.0.44
Default catalog/schema: bai2/undefined
Autocommit mode: undefined/unknown
Isolation level: REPEATABLE_READ [default REPEATABLE_READ]
JDBC fetch size: none
Pool: DataSourceConnectionProvider
Minimum pool size: undefined/unknown
Maximum pool size: undefined/unknown
2026-08-17T15:34:43.399+07:00  INFO 13932 --- [bai2] [  restartedMain] org.hibernate.orm.core                   : HHH000489: No JTA platform available (set 'hibernate.transaction.jta.platform' to enable JTA platform integration)
2026-08-17T15:34:43.462+07:00  INFO 13932 --- [bai2] [  restartedMain] j.LocalContainerEntityManagerFactoryBean : Initialized JPA EntityManagerFactory for persistence unit 'default'
2026-08-17T15:34:43.528+07:00  WARN 13932 --- [bai2] [  restartedMain] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-08-17T15:34:43.936+07:00  INFO 13932 --- [bai2] [  restartedMain] o.s.boot.tomcat.TomcatWebServer          : Tomcat started on port 8080 (http) with context path '/'
2026-08-17T15:34:43.936+07:00  INFO 13932 --- [bai2] [  restartedMain] com.bai2.Bai2Application                 : Started Bai2Application in 4.726 seconds (process running for 6.056)
