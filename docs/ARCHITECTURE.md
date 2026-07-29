# SupportDesk mimarisi

## Büyük resim

Bağımlılık yönü daima içeri doğrudur:

```text
HTTP / JWT / Scheduler                 PostgreSQL / BCrypt / Strategy
          |                                         |
          v                                         v
   inbound adapters  -->  application ports  <-- outbound adapters
                              |
                              v
                         pure domain
```

İç katmanlar dış adapter'ları bilmez. Spring nesneleri oluşturur, adapter'ları portlara bağlar ve
application servislerinin transaction sınırlarını yönetir. `ApplicationConfig` composition
root'tur.

## Paketler

```text
com.codems.supportdesk
├── domain
│   ├── model              Ticket, User, Comment, enum'lar
│   └── exception          Saf domain kural hataları
├── application
│   ├── model              Actor
│   ├── port.in            Use-case sözleşmeleri ve command'lar
│   ├── port.out           Repository, token, password, security portları
│   └── service            Use-case implementasyonları
├── adapter
│   ├── in.web             Controller, request/response DTO
│   ├── in.security        JWT filter ve current actor adapter
│   ├── in.scheduling      SLA job
│   ├── in.bootstrap       Opsiyonel ilk admin oluşturma
│   ├── out.persistence    JPA entity/repository/mapper adapter'ları
│   ├── out.security       BCrypt adapter
│   └── out.assignment     Strategy implementasyonu
└── common
    ├── config             Composition, MVC versioning, OpenAPI
    ├── exception          HTTP exception mapping
    ├── exceptions.types   Shared ErrorType/BaseException catalog
    ├── security           Spring Security outer-layer config
    └── validation         Web request validation
```

## Bir isteğin yolculuğu

Ticket oluşturma örneği:

1. `TicketController`, web DTO'sunu `CreateTicketCommand` nesnesine çevirir.
2. `TicketService`, `CurrentActorPort` üzerinden JWT'den türetilen aktörü alır.
3. Saf `Ticket.create` factory'si OPEN durumunu ve priority bazlı SLA tarihini hesaplar.
4. `TicketRepositoryPort` çağrılır.
5. `TicketPersistenceAdapter`, domain modelini `TicketJpaEntity` nesnesine map eder.
6. Controller domain sonucunu tekrar response DTO'suna map eder.

Domain nesnesi bu akışın hiçbir yerinde servlet, Spring annotation, JPA entity veya JSON tipi
görmez.

## Exception modeli

Application hataları `BaseException` üzerinden standartlaştırılır. Her hata `ErrorType`
sözleşmesinden gelen sabit bir `code`, varsayılan `message` ve Spring `HttpStatus` taşır; ayrıca
opsiyonel `validationErrors` ve `details` alanları vardır. `CommonErrorType` ortak hata
kataloğudur.

Bu proje konvansiyonunda ortak exception modeli doğrudan `HttpStatus` kullanır.
`GlobalExceptionHandler`, security entry point ve access denied handler aynı hata kataloğunu
kullanır.

## Transaction sınırları

Application service sınıflarında varsayılan transaction `@Transactional(readOnly = true)` olarak
tanımlıdır. Listeleme, detay ve login işlemleri bu salt-okunur transaction'ı kullanır. Ticket
oluşturma, assignment, comment, status değişimi, registration, rol güncelleme ve SLA escalation
metotları `@Transactional` ile yazma transaction'ı açar. Constructor'lar Lombok
`@RequiredArgsConstructor` ile final port alanlarından üretilir.

## Yetkilendirme

JWT filter token imzası ve süresini kontrol eder, kullanıcıyı veritabanından yeniden doğrular ve
Spring Security context'ini kurar. Application katmanı framework context'ini doğrudan okumaz;
`CurrentActorPort` üzerinden `Actor` alır.

İki savunma katmanı vardır:

- `SecurityPaths` içindeki `adminPaths` yalnızca ADMIN'e, `agentPaths` ise AGENT ve ADMIN'e
  açılır. Role kontrolü merkezi `SecurityFilterChain` içinde yapılır.
- Ownership ve assignment gibi kaynağın içeriğine bağlı kontroller application service içinde
  uygulanır. Controller'larda role tabanlı `@PreAuthorize` kullanılmaz.

Görünürlük kuralları:

- USER: yalnızca kendi açtığı ticket'lar.
- AGENT: yalnızca kendisine atanmış queue.
- ADMIN: bütün ticket'lar.

## Ticket state machine

```text
OPEN -> IN_PROGRESS -> WAITING_CUSTOMER
          ^     |              |
          |     v              v
          +-- RESOLVED <-------+
                 |
                 v
               CLOSED
```

Gerçekte `RESOLVED -> IN_PROGRESS` yeniden açma geçişi de desteklenir. `CLOSED` terminal
durumdur. Geçiş tablosu `Ticket` aggregate'ının içindedir; controller veya persistence katmanı
durum uyduramaz.

## Persistence ve migration

JPA entity'leri yalnızca outbound persistence adapter'ındadır. `tickets.version` optimistic
locking içindir. Soft delete, `deleted_at` ve Hibernate `@SQLRestriction` ile uygulanır; ticket
business status enum'una teknik `DELETED` değeri eklenmemiştir.

`TicketJpaEntity` ayrıca ortak `HibernateFilters` sabitleriyle auto-enabled `@FilterDef` ve
`@Filter` kullanır. Hem load-by-key hem sorgularda `deleted_at is null` koşulu uygulanır.

Şema değişiklikleri yalnızca `src/main/resources/db/migration` altındaki Flyway migration'larıyla
yapılır. `ddl-auto=validate`, mapping ile migration farkını başlangıçta yakalar.

## Bonus bileşenleri

- SLA: `Priority` kendi süresini taşır; due date ticket oluşturulurken hesaplanır.
- Escalation: scheduled inbound adapter, `SlaEscalationUseCase` çağırır. Job interval property ile
  değiştirilebilir.
- Assignment Strategy: `AssignmentStrategyPort` arayüzüdür. Varsayılan adapter least-loaded
  algoritmasıdır. Round-robin için application katmanını değiştirmeden yeni adapter yazılabilir.

## Yeni özellik ekleme reçetesi

1. Kuralı domain'e koyun.
2. Operasyonu `port.in` altında command-style use case olarak tanımlayın.
3. Gerekli dış kaynağı `port.out` olarak tanımlayın.
4. Application service'i saf Java olarak yazın ve unit test edin.
5. Web/persistence adapter'larını ekleyin.
6. Yeni tablo/kolon varsa yeni Flyway migration yazın; eski migration'ı değiştirmeyin.
