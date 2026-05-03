# Spring ApplicationContext — Tổng hợp & Cập nhật

> **Nguồn gốc:** Bài viết được tổng hợp dựa trên tutorial [The Spring ApplicationContext](https://www.baeldung.com/spring-application-context) của Baeldung.
>
> **Lưu ý:** Bài viết gốc trên Baeldung được viết từ thời Spring 4-5 / JUnit 4. Tài liệu này giữ nguyên code cũ để tham khảo, đồng thời bổ sung code mới chuẩn cho **Spring 6 / Spring Boot 3 / JUnit 5** ở ngay bên cạnh — giúp bạn nhận biết phần nào đã lỗi thời.

---

## Mục lục

1. [Tổng quan](#1-tổng-quan)
2. [Interface ApplicationContext](#2-interface-applicationcontext)
3. [Spring Bean là gì?](#3-spring-bean-là-gì)
4. [Các cách cấu hình Bean](#4-các-cách-cấu-hình-bean)
   - 4.1. [Java-Based Configuration](#41-java-based-configuration)
   - 4.2. [Annotation-Based Configuration](#42-annotation-based-configuration)
   - 4.3. [XML-Based Configuration](#43-xml-based-configuration)
5. [Các loại ApplicationContext](#5-các-loại-applicationcontext)
   - 5.1. [AnnotationConfigApplicationContext](#51-annotationconfigapplicationcontext)
   - 5.2. [AnnotationConfigWebApplicationContext](#52-annotationconfigwebapplicationcontext)
   - 5.3. [XmlWebApplicationContext](#53-xmlwebapplicationcontext)
   - 5.4. [FileSystemXmlApplicationContext](#54-filesystemxmlapplicationcontext)
   - 5.5. [ClassPathXmlApplicationContext](#55-classpathxmlapplicationcontext)
6. [Tính năng bổ sung](#6-tính-năng-bổ-sung)
7. [Message Resolution & i18n](#7-message-resolution--i18n)
8. [Event Handling](#8-event-handling)
9. [Tổng kết](#9-tổng-kết)

---

## 1. Tổng quan

Một trong những tính năng cốt lõi của Spring Framework là **IoC Container (Inversion of Control container)** — chịu trách nhiệm quản lý vòng đời các object trong ứng dụng. Spring sử dụng **Dependency Injection** để hiện thực hóa nguyên lý IoC.

Trong tài liệu này, chúng ta sẽ khám phá interface `ApplicationContext` — interface trung tâm đại diện cho IoC container của Spring.

---

## 2. Interface ApplicationContext

Hai interface đại diện cho Spring IoC container:

- **`BeanFactory`** — interface gốc để truy cập container, cung cấp các chức năng cơ bản nhất để quản lý bean.
- **`ApplicationContext`** — interface con của `BeanFactory`, kế thừa toàn bộ chức năng của `BeanFactory` và bổ sung thêm nhiều tính năng cấp doanh nghiệp.

Các tính năng nổi bật riêng có của `ApplicationContext`:

- Resolving messages (xử lý message)
- Hỗ trợ internationalization (i18n)
- Publishing events (phát sự kiện)
- Application-layer specific contexts (context dành riêng cho từng tầng ứng dụng)

→ Vì thế, `ApplicationContext` được dùng làm **container mặc định** trong hầu hết các dự án Spring.

---

## 3. Spring Bean là gì?

**Bean** trong Spring là một object được container instantiate (tạo), assemble (lắp ráp các dependency), và manage (quản lý vòng đời).

### Có nên đăng ký mọi object làm bean không?

**Không nên.** Theo best practice, chỉ những loại object sau mới nên là bean:

- Service layer objects
- Data access objects (DAO/Repository)
- Presentation objects (controller)
- Infrastructure objects: `SessionFactory`, JMS Queue, DataSource,...

**KHÔNG nên** đưa các **fine-grained domain object** (User, Order, Product,...) vào container. Các object này thường được tạo trong DAO hoặc business logic, có nhiều instance, có state — không phù hợp với singleton scope mặc định.

### Code mẫu — class sẽ được dùng làm bean

#### ❌ CODE CŨ (Baeldung — field injection)

```java
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    // getters and setters
}
```

> **Vấn đề:** Field injection đã không còn được khuyến nghị từ lâu. Khó test, không thể `final`, ẩn dependency.

#### ✅ CODE MỚI (Spring 6 — constructor injection)

```java
@Service
public class AccountService {

    private final AccountRepository accountRepository;

    // Spring 4.3+ tự inject khi class chỉ có 1 constructor — không cần @Autowired
    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }
}
```

> **Lý do nên dùng constructor injection:**
> - Cho phép `final` field → immutable, thread-safe
> - Phát hiện circular dependency ngay lúc khởi động
> - Test unit dễ — chỉ cần `new AccountService(mockRepo)`
> - Tường minh — class công khai cần gì để hoạt động

---

## 4. Các cách cấu hình Bean

### 4.1. Java-Based Configuration

Đây là cách cấu hình **mới nhất và được khuyến nghị**, có sẵn từ Spring 3.0. Sử dụng các method có annotation `@Bean` bên trong class có annotation `@Configuration`.

#### ❌ CODE CŨ (Baeldung)

```java
@Configuration
public class AccountConfig {

    @Bean
    public AccountService accountService() {
        return new AccountService(accountRepository());
    }

    @Bean
    public AccountRepository accountRepository() {
        return new AccountRepository();
    }
}
```

> Code này vẫn hoạt động trong Spring 6, nhưng giả định `AccountService` đã có constructor nhận `AccountRepository`.

#### ✅ CODE MỚI (Spring 6 — đầy đủ và rõ ràng hơn)

```java
@Configuration
public class AccountConfig {

    @Bean
    public AccountRepository accountRepository() {
        return new AccountRepository();
    }

    @Bean
    public AccountService accountService(AccountRepository accountRepository) {
        // Spring tự inject AccountRepository vào tham số method
        // — không cần gọi accountRepository() trực tiếp
        return new AccountService(accountRepository);
    }
}
```

> **Khác biệt quan trọng:** Trong code mới, Spring inject `AccountRepository` qua tham số method `@Bean`. Cách này tường minh hơn và **không phụ thuộc vào CGLIB proxy** của `@Configuration`.

---

### 4.2. Annotation-Based Configuration

Spring 2.5 giới thiệu cấu hình dựa trên annotation. Các annotation phổ biến: `@Component`, `@Service`, `@Repository`, `@Controller`, `@Autowired`, `@Qualifier`,...

#### ❌ CODE CŨ (Baeldung — XML kích hoạt component scan)

```xml
<context:component-scan base-package="com.baeldung.applicationcontext"/>
```

```java
@Component
public class AccountRepository {
    // ...
}

@Component
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;
}
```

#### ✅ CODE MỚI (Spring 6 — Java config + stereotype annotation chuẩn)

```java
// Khai báo @ComponentScan trong config class
@Configuration
@ComponentScan(basePackages = "com.example.applicationcontext")
public class AppConfig {
}

// Dùng @Repository thay vì @Component cho data access layer
@Repository
public class AccountRepository {
    // ...
}

// Dùng @Service thay vì @Component cho service layer
@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }
}
```

> **Trong Spring Boot:** Annotation `@SpringBootApplication` đã bao gồm `@ComponentScan` mặc định scan từ package của class `Application` trở xuống — không cần khai báo riêng.

---

### 4.3. XML-Based Configuration

Cách cấu hình truyền thống nhất, dùng file XML để định nghĩa bean.

#### ❌ CODE CŨ (Baeldung)

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
       xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
       xsi:schemaLocation="
         http://www.springframework.org/schema/beans
         http://www.springframework.org/schema/beans/spring-beans.xsd">

    <bean id="accountService"
          class="com.baeldung.applicationcontext.AccountService">
        <constructor-arg name="accountRepository" ref="accountRepository"/>
    </bean>

    <bean id="accountRepository"
          class="com.baeldung.applicationcontext.AccountRepository"/>

</beans>
```

#### ✅ KHUYẾN NGHỊ (Spring 6 — không dùng XML cho code mới)

XML config vẫn còn hỗ trợ trong Spring 6, nhưng **hầu như không nên dùng cho project mới**. Hãy ưu tiên Java-based + Annotation-based config:

```java
@Configuration
@ComponentScan("com.example")
public class AppConfig {
    // Spring tự scan @Service, @Repository, @Controller
    // Không cần khai báo bean thủ công nữa
}
```

> **Khi nào còn cần XML:**
> - Maintain code legacy
> - Tích hợp với hệ thống cũ
> - Khai báo bean rất phức tạp mà annotation không tiện

---

## 5. Các loại ApplicationContext

Spring cung cấp nhiều implementation của `ApplicationContext` cho các nhu cầu khác nhau.

### 5.1. AnnotationConfigApplicationContext

Class này được giới thiệu từ Spring 3.0, nhận input là các class có annotation `@Configuration`, `@Component`, hoặc JSR-330.

#### ❌ CODE CŨ (Baeldung)

```java
ApplicationContext context = new AnnotationConfigApplicationContext(AccountConfig.class);
AccountService accountService = context.getBean(AccountService.class);
```

#### ✅ CODE MỚI (Spring 6 — best practice với try-with-resources)

```java
public static void main(String[] args) {
    // try-with-resources tự động đóng context khi xong
    try (ConfigurableApplicationContext context = 
            new AnnotationConfigApplicationContext(AccountConfig.class)) {
        
        AccountService accountService = context.getBean(AccountService.class);
        accountService.doSomething();
        
    } // context.close() tự động được gọi → @PreDestroy chạy
}
```

> **Trong Spring Boot:** Bạn hầu như không bao giờ tạo `ApplicationContext` thủ công. Chỉ cần:
> ```java
> @SpringBootApplication
> public class Application {
>     public static void main(String[] args) {
>         SpringApplication.run(Application.class, args);
>     }
> }
> ```

---

### 5.2. AnnotationConfigWebApplicationContext

Phiên bản web của `AnnotationConfigApplicationContext`, dùng khi cấu hình `ContextLoaderListener` hoặc `DispatcherServlet` của Spring MVC trong `web.xml`. Từ Spring 3.0, có thể cấu hình bằng Java code.

#### ❌ CODE CŨ (Baeldung — viết tay, thiếu refresh và đăng ký servlet)

```java
public class MyWebApplicationInitializer implements WebApplicationInitializer {

    public void onStartup(ServletContext container) throws ServletException {
        AnnotationConfigWebApplicationContext context = 
            new AnnotationConfigWebApplicationContext();
        context.register(AccountConfig.class);
        context.refresh();
        context.setServletContext(container);

        // Servlet configuration
    }
}
```

> **Vấn đề:** Code này không đăng ký `DispatcherServlet`, không đăng ký `ContextLoaderListener`. Comment `// Servlet configuration` cho thấy phần quan trọng nhất bị bỏ trống.

#### ✅ CODE MỚI (Spring 6 — đầy đủ, hoặc dùng helper class)

**Cách 1 — Đầy đủ:**

```java
public class MyWebApplicationInitializer implements WebApplicationInitializer {

    @Override
    public void onStartup(ServletContext container) throws ServletException {
        AnnotationConfigWebApplicationContext context = 
            new AnnotationConfigWebApplicationContext();
        context.register(AppConfig.class);

        // Đăng ký listener — quản lý lifecycle root context
        container.addListener(new ContextLoaderListener(context));

        // Đăng ký DispatcherServlet — chuyển request đến Spring MVC
        ServletRegistration.Dynamic dispatcher = container.addServlet(
                "dispatcher", new DispatcherServlet(context));
        dispatcher.setLoadOnStartup(1);
        dispatcher.addMapping("/");
    }
}
```

**Cách 2 — Dùng `AbstractAnnotationConfigDispatcherServletInitializer` (gọn hơn):**

```java
public class MyWebInitializer 
        extends AbstractAnnotationConfigDispatcherServletInitializer {

    @Override
    protected Class<?>[] getRootConfigClasses() {
        return new Class[] { RootConfig.class };  // service, repository
    }

    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class[] { WebMvcConfig.class };  // controller, view resolver
    }

    @Override
    protected String[] getServletMappings() {
        return new String[] { "/" };
    }
}
```

> **Trong Spring Boot 3:** Toàn bộ phần này được Spring Boot xử lý tự động — bạn **không cần viết** `WebApplicationInitializer`.

---

### 5.3. XmlWebApplicationContext

Dùng khi cấu hình XML cho web app.

#### ❌ CODE CŨ (Baeldung — thiếu refresh, thiếu đăng ký servlet)

```java
public class MyXmlWebApplicationInitializer implements WebApplicationInitializer {

    public void onStartup(ServletContext container) throws ServletException {
        XmlWebApplicationContext context = new XmlWebApplicationContext();
        context.setConfigLocation("/WEB-INF/spring/applicationContext.xml");
        context.setServletContext(container);

        // Servlet configuration
    }
}
```

> **Vấn đề lớn:**
> - Không gọi `context.refresh()` → bean không bao giờ được tạo
> - Không đăng ký `DispatcherServlet` → request HTTP sẽ trả 404
> - Comment `// Servlet configuration` thay cho code thật sự cần thiết

#### ✅ CODE MỚI (Spring 6 — đầy đủ)

```java
public class MyXmlWebApplicationInitializer implements WebApplicationInitializer {

    @Override
    public void onStartup(ServletContext container) throws ServletException {
        // 1. Tạo XML-based context
        XmlWebApplicationContext context = new XmlWebApplicationContext();
        context.setConfigLocation("/WEB-INF/spring/applicationContext.xml");

        // 2. Đăng ký listener — context sẽ tự refresh()
        container.addListener(new ContextLoaderListener(context));

        // 3. Đăng ký DispatcherServlet
        ServletRegistration.Dynamic dispatcher = container.addServlet(
                "dispatcher", new DispatcherServlet(context));
        dispatcher.setLoadOnStartup(1);
        dispatcher.addMapping("/");
    }
}
```

> **Lưu ý:** Khi truyền `context` vào `DispatcherServlet`/`ContextLoaderListener`, Spring tự gọi `refresh()` — bạn không phải gọi tay.

---

### 5.4. FileSystemXmlApplicationContext

Dùng để load file XML config từ filesystem hoặc URL. Phù hợp khi cần load `ApplicationContext` programmatically — thường gặp trong test harness và standalone application.

#### ❌ CODE CŨ (Baeldung)

```java
String path = "C:/myProject/src/main/resources/applicationcontext/account-bean-config.xml";

ApplicationContext context = new FileSystemXmlApplicationContext(path);
AccountService accountService = context.getBean("accountService", AccountService.class);
```

#### ✅ CODE MỚI (Spring 6 — try-with-resources, tránh hardcode path)

```java
// Lấy path từ config/property thay vì hardcode
String path = System.getProperty("config.path", 
    "/etc/myapp/account-bean-config.xml");

try (ConfigurableApplicationContext context = 
        new FileSystemXmlApplicationContext(path)) {
    
    AccountService accountService = context.getBean(AccountService.class);
    accountService.doSomething();
}
```

> **Cảnh báo bảo mật:** Hardcode đường dẫn tuyệt đối Windows-style trong source code (như Baeldung làm) là practice xấu — không portable, dễ leak thông tin hệ thống.

---

### 5.5. ClassPathXmlApplicationContext

Dùng để load file XML config từ **classpath**. Phổ biến nhất cho XML-based config.

#### ❌ CODE CŨ (Baeldung)

```java
ApplicationContext context = 
    new ClassPathXmlApplicationContext("applicationcontext/account-bean-config.xml");
AccountService accountService = context.getBean("accountService", AccountService.class);
```

#### ✅ CODE MỚI (Spring 6 — getBean theo type, try-with-resources)

```java
try (ConfigurableApplicationContext context = 
        new ClassPathXmlApplicationContext("applicationcontext/account-bean-config.xml")) {
    
    // Lấy bean theo type — type-safe, không cần cast
    AccountService accountService = context.getBean(AccountService.class);
    accountService.doSomething();
}
```

> **Lỗi thường gặp:** Đặt `src/main/resources/` trong path → SAI.
> File trong `src/main/resources/` được Maven copy lên root classpath → chỉ cần ghi tên file:
> - `src/main/resources/beans.xml` → `"beans.xml"` ✅
> - `src/main/resources/config/db.xml` → `"config/db.xml"` ✅
> - `"src/main/resources/beans.xml"` ❌

---

## 6. Tính năng bổ sung

`ApplicationContext` còn có các tính năng:

- **Resource Access** — đọc file/URL/classpath qua interface `Resource`
- **Easy AOP Integration** — tích hợp Spring AOP
- **Application-layer specific contexts** — context theo tầng (root, web, dispatcher)

### Isolated context cho test (test riêng từng module)

#### ❌ CODE CŨ (Baeldung — JUnit 4)

```java
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = { Module1Config.class })
public class TestClass1 {

    @Autowired
    ApplicationContext context1;

    // Test cases
}

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = { Module2Config.class })
public class TestClass2 {

    @Autowired
    ApplicationContext context2;

    // Test cases
}
```

> **Vấn đề:**
> - `@RunWith` và `SpringJUnit4ClassRunner` là JUnit 4 — đã bị xóa trong Spring 7
> - JUnit 4 đã quá cũ (thay bằng JUnit 5 từ 2017)
> - Trong Spring 6+, code này **không compile** được

#### ✅ CODE MỚI (Spring 6 — JUnit 5)

```java
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import static org.assertj.core.api.Assertions.assertThat;

@SpringJUnitConfig(classes = Module1Config.class)
class TestClass1 {

    @Autowired
    ApplicationContext context1;

    @Test
    void contextLoadsForModule1() {
        assertThat(context1).isNotNull();
    }
}

@SpringJUnitConfig(classes = Module2Config.class)
class TestClass2 {

    @Autowired
    ApplicationContext context2;

    @Test
    void contextLoadsForModule2() {
        assertThat(context2).isNotNull();
    }
}
```

> **Lưu ý chuyển đổi:**
> - `@RunWith(SpringJUnit4ClassRunner.class)` → xóa, thay bằng `@SpringJUnitConfig` (gộp `@ExtendWith(SpringExtension.class)` + `@ContextConfiguration`)
> - `import org.junit.Test` → `import org.junit.jupiter.api.Test`
> - `public class` → `class` (JUnit 5 không cần `public`)

---

## 7. Message Resolution & i18n

`ApplicationContext` extend interface `MessageSource` → hỗ trợ message resolution và internationalization. Spring có 3 implementation:

| Class | Mục đích |
|---|---|
| `StaticMessageSource` | Add message programmatically — chỉ phù hợp cho test |
| `ResourceBundleMessageSource` | Phổ biến nhất, dùng `ResourceBundle` của JDK |
| `ReloadableResourceBundleMessageSource` | Hỗ trợ hot-reload, đọc từ bất kỳ Spring resource location nào |

### Tạo file `messages.properties` ở classpath

```properties
account.name=TestAccount
```

#### ❌ CODE CŨ (Baeldung — ResourceBundleMessageSource đơn giản)

```java
@Bean
public MessageSource messageSource() {
    ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();
    messageSource.setBasename("config/messages");
    return messageSource;
}
```

```java
@Autowired
private MessageSource messageSource;

// Sử dụng:
messageSource.getMessage("account.name", null, Locale.ENGLISH);
```

#### ✅ CODE MỚI (Spring 6 — đầy đủ với UTF-8, hot-reload, fallback)

```java
@Configuration
public class MessageConfig {

    @Bean
    public MessageSource messageSource() {
        ReloadableResourceBundleMessageSource source = 
            new ReloadableResourceBundleMessageSource();
        
        source.setBasename("classpath:messages/messages");
        source.setDefaultEncoding(StandardCharsets.UTF_8.name());  // BẮT BUỘC cho VN/JA/CN
        source.setFallbackToSystemLocale(false);                   // Control rõ ràng
        source.setCacheSeconds(10);                                // Hot-reload mỗi 10s
        source.setUseCodeAsDefaultMessage(true);                   // Trả key khi không tìm thấy
        
        return source;
    }
}
```

```java
@Service
public class AccountService {

    private final MessageSource messageSource;

    // Constructor injection — không dùng @Autowired field
    public AccountService(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public String getAccountName(Locale locale) {
        return messageSource.getMessage("account.name", null, locale);
    }
}
```

> **Trong Spring Boot:** Bạn **không cần khai báo `@Bean MessageSource`** — Spring Boot tự pickup file `messages.properties` ở classpath root. Chỉ cần config:
>
> ```properties
> # application.properties
> spring.messages.basename=messages/messages
> spring.messages.encoding=UTF-8
> spring.messages.cache-duration=10s
> spring.messages.fallback-to-system-locale=false
> ```

---

## 8. Event Handling

`ApplicationContext` hỗ trợ event handling qua class `ApplicationEvent` và interface `ApplicationListener`. Có sẵn các built-in event:

- `ContextStartedEvent`
- `ContextStoppedEvent`
- `ContextRefreshedEvent`
- `ContextClosedEvent`
- `RequestHandledEvent` (web)

Ngoài ra có thể tự tạo custom event cho business logic.

### 8.1. Tạo custom event

#### ❌ CODE CŨ (Baeldung — extends ApplicationEvent)

```java
public class UserRegisteredEvent extends ApplicationEvent {

    private final String userId;

    public UserRegisteredEvent(Object source, String userId) {
        super(source);
        this.userId = userId;
    }

    public String getUserId() { return userId; }
}
```

#### ✅ CODE MỚI (Spring 6 — POJO, không cần extends)

```java
// Spring 4.2+ — POJO event, gọn và sạch hơn
public class UserRegisteredEvent {

    private final String userId;
    private final String email;

    public UserRegisteredEvent(String userId, String email) {
        this.userId = userId;
        this.email = email;
    }

    public String getUserId() { return userId; }
    public String getEmail() { return email; }
}
```

> **Spring tự bọc POJO event** trong `PayloadApplicationEvent` khi publish — bạn không cần làm gì thêm.

### 8.2. Publish event

#### ❌ CODE CŨ (Baeldung — implement ApplicationEventPublisherAware)

```java
public class UserService implements ApplicationEventPublisherAware {

    private ApplicationEventPublisher publisher;

    @Override
    public void setApplicationEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void register(String userId) {
        publisher.publishEvent(new UserRegisteredEvent(this, userId));
    }
}
```

#### ✅ CODE MỚI (Spring 6 — constructor injection)

```java
@Service
public class UserService {

    private final ApplicationEventPublisher publisher;

    public UserService(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void register(String userId, String email) {
        publisher.publishEvent(new UserRegisteredEvent(userId, email));
    }
}
```

### 8.3. Listen event

#### ❌ CODE CŨ (Baeldung — implement ApplicationListener)

```java
public class UserRegisteredListener 
        implements ApplicationListener<UserRegisteredEvent> {

    @Override
    public void onApplicationEvent(UserRegisteredEvent event) {
        System.out.println("User registered: " + event.getUserId());
    }
}
```

#### ✅ CODE MỚI (Spring 6 — @EventListener annotation)

```java
@Component
public class UserEventListener {

    // Listener đơn giản
    @EventListener
    public void sendWelcomeEmail(UserRegisteredEvent event) {
        System.out.println("Sending welcome to: " + event.getEmail());
    }

    // Async listener — chạy ở thread riêng (cần @EnableAsync ở config)
    @Async
    @EventListener
    public void notifyExternalSystem(UserRegisteredEvent event) {
        // gọi API chậm không block thread chính
    }

    // Listener có điều kiện — chỉ chạy nếu thỏa SpEL
    @EventListener(condition = "#event.email.endsWith('@vip.com')")
    public void handleVipUser(UserRegisteredEvent event) {
        System.out.println("VIP user!");
    }

    // Chỉ chạy sau khi transaction commit thành công
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void afterTransaction(UserRegisteredEvent event) {
        // không gửi email nếu transaction rollback
    }
}
```

> **Ưu điểm `@EventListener`:**
> - Một class có thể có nhiều listener method
> - Hỗ trợ `condition` qua SpEL
> - Hỗ trợ async với `@Async`
> - Hỗ trợ transaction-aware với `@TransactionalEventListener`
> - Không cần implement interface

### 8.4. Listen built-in events

#### ❌ CODE CŨ (Baeldung — implement interface)

```java
public class StartupListener 
        implements ApplicationListener<ContextRefreshedEvent> {

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        System.out.println("Context refreshed");
    }
}
```

#### ✅ CODE MỚI (Spring 6 — @EventListener)

```java
@Component
public class StartupListener {

    // ApplicationReadyEvent — an toàn nhất cho Spring Boot
    // (sau khi context refresh + sau khi runners chạy xong)
    @EventListener
    public void onReady(ApplicationReadyEvent event) {
        System.out.println("Application READY to serve requests");
    }

    @EventListener
    public void onShutdown(ContextClosedEvent event) {
        System.out.println("Application shutting down");
    }
}
```

---

## 9. Tổng kết

### Bảng so sánh nhanh — Cũ vs Mới

| Khía cạnh | ❌ Code cũ (Baeldung) | ✅ Code mới (Spring 6 / Boot 3) |
|---|---|---|
| **Inject** | Field injection (`@Autowired private`) | Constructor injection (`final` field) |
| **Component** | `@Component` | `@Service` / `@Repository` / `@Controller` |
| **Config** | XML | Java config + Annotation |
| **Test runner** | `@RunWith(SpringJUnit4ClassRunner.class)` | `@SpringJUnitConfig` (JUnit 5) |
| **Test annotation** | `org.junit.Test` | `org.junit.jupiter.api.Test` |
| **Custom event** | `extends ApplicationEvent` | POJO thuần |
| **Listener** | `implements ApplicationListener<E>` | `@EventListener` annotation |
| **Event publisher** | `implements ApplicationEventPublisherAware` | Inject `ApplicationEventPublisher` qua constructor |
| **Resource cleanup** | Tự gọi `context.close()` | try-with-resources |
| **MessageSource** | Tự khai báo `@Bean` | Spring Boot auto-config |
| **Web bootstrap** | `WebApplicationInitializer` thủ công | Spring Boot tự lo |

### Khuyến nghị thực tế

1. **Dùng Spring Boot** trừ khi có lý do đặc biệt phải dùng Spring Framework thuần
2. **Constructor injection > field injection** trong mọi trường hợp
3. **Java config > XML config** — chỉ giữ XML cho code legacy
4. **JUnit 5 + AssertJ** — đừng đụng đến JUnit 4 nữa
5. **`@EventListener` > `ApplicationListener`** — gọn và linh hoạt hơn
6. **POJO event > extends ApplicationEvent** — không phụ thuộc Spring API trong domain class
7. **`@TransactionalEventListener`** khi event trigger các side-effect cần đồng bộ với DB

### Tài liệu tham khảo

- [Bài viết gốc Baeldung — The Spring ApplicationContext](https://www.baeldung.com/spring-application-context)
- [Spring Framework Reference — IoC Container](https://docs.spring.io/spring-framework/reference/core/beans.html)
- [Spring Framework Reference — Application Events](https://docs.spring.io/spring-framework/reference/core/beans/context-introduction.html)
- [Spring Boot Reference Documentation](https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle/)
- [Migrating to Spring Framework 6.x](https://github.com/spring-projects/spring-framework/wiki/Upgrading-to-Spring-Framework-6.x)

---

> **Lời kết:** Bài viết Baeldung gốc rất tốt để hiểu **khái niệm** ApplicationContext, nhưng **code mẫu đã lỗi thời** ở nhiều chỗ. Khi học Spring trong năm 2026, hãy kết hợp tài liệu cũ (để hiểu nguyên lý) với tài liệu mới (để viết code đúng chuẩn hiện hành).
