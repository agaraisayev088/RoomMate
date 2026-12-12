# RoomMate — Tələbələr üçün Otaq Yoldaşı və Kirayə Mənzil Platforması

**RoomMate** Azərbaycanda təhsil alan universitet tələbələri üçün otaq yoldaşı tapmaq və münasib qiymətli kirayə mənzilləri kəşf etmək məqsədilə hazırlanmış tam funksional veb tətbiqdir.

## İstifadə olunan texnologiyalar
- **Java 21**
- **Spring Boot 3.3.5** (Spring MVC, Spring Data JPA / Hibernate, Spring Security)
- **Thymeleaf** (server tərəfli HTML şablonları)
- **HTML5 & CSS3** (JavaScript istifadə olunmayıb)
- **PostgreSQL 16** (Docker Compose vasitəsilə)
- **Maven**

## İstifadəçi rolları və funksionallıq
1. **Tələbə (`STUDENT`)**:
   - Qeydiyyat, giriş və çıxış
   - Tələbə profilinin yaradılması və redaktəsi (universitet, yaş, cins, aylıq büdcə, üstünlük verilən ərazi, haqqımda)
   - Otaq yoldaşı axtarışı elanı yaratmaq, redaktə etmək və silmək
   - Digər tələbələrin elanlarını ərazi, universitet və büdcəyə görə axtarmaq və profillərinə baxmaq
   - Kirayə mənzilləri ərazi, qiymət və otaq sayına görə filtrləmək, ətraflı məlumat və ev sahibinin əlaqə məlumatlarını görmək
2. **Ev sahibi (`OWNER`)**:
   - Qeydiyyat, giriş və çıxış
   - Profil məlumatlarını yeniləmək
   - Kirayə mənzil elanı dərc etmək, redaktə etmək və silmək
   - Öz yerləşdirdiyi bütün mənzil elanlarını idarə etmək

## Layihə quruluşu
```text
D:\Web Project\RoomMate
├── docker-compose.yml
├── pom.xml
├── README.md
└── src/main/
    ├── java/com/roommate/
    │   ├── RoomMateApplication.java
    │   ├── config/
    │   │   └── SecurityConfig.java
    │   ├── controller/
    │   │   ├── AuthController.java
    │   │   ├── HomeController.java
    │   │   ├── ListingController.java
    │   │   ├── OwnerController.java
    │   │   └── StudentController.java
    │   ├── entity/
    │   │   ├── ApartmentListing.java
    │   │   ├── Role.java
    │   │   ├── RoommatePost.java
    │   │   ├── StudentProfile.java
    │   │   └── User.java
    │   ├── repository/
    │   │   ├── ApartmentListingRepository.java
    │   │   ├── RoommatePostRepository.java
    │   │   ├── StudentProfileRepository.java
    │   │   └── UserRepository.java
    │   └── service/
    │       ├── ApartmentListingService.java
    │       ├── CustomUserDetailsService.java
    │       ├── RoommatePostService.java
    │       ├── StudentProfileService.java
    │       └── UserService.java
    └── resources/
        ├── application.properties
        ├── static/css/style.css
        └── templates/
            ├── index.html
            ├── auth/
            ├── error/
            ├── fragments/
            ├── listings/
            ├── owner/
            └── student/
```

## Quraşdırma və işə salma

### 1. PostgreSQL verilənlər bazasını işə salın
Docker Desktop açıq olduqdan sonra layihə qovluğunda aşağıdakı əmri icra edin:

```powershell
cd "D:\Web Project\RoomMate"
docker compose up -d
```

Verilənlər bazası parametrləri (`src/main/resources/application.properties`):
- **Host:** `localhost:5433`
- **Verilənlər bazası:** `roommate_db`
- **İstifadəçi:** `roommate_user`
- **Şifrə:** `roommate_password`

(İstəsəniz DBeaver vasitəsilə bu parametrlərlə bazaya qoşulub `users`, `student_profiles`, `roommate_posts`, `apartment_listings` cədvəllərini görə bilərsiniz.)

### 2. Tətbiqi işə salın
IntelliJ IDEA-da `D:\Web Project\RoomMate` qovluğunu açıb `RoomMateApplication` sinfini işə sala bilərsiniz, yaxud PowerShell-də:

```powershell
cd "D:\Web Project\RoomMate"
& "D:\Intellij IDEA\IntelliJ IDEA 2026.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd" spring-boot:run
```

### 3. Brauzerdə açın
Tətbiq işə düşdükdən sonra brauzerdə bu ünvana daxil olun:

`http://localhost:8080`
