# Folder Structure

```
online-judge/
├── docker-compose.yml
├── .env.example
├── .gitignore
├── README.md
├── docs/
│   ├── ARCHITECTURE.md  API.md  DATABASE.md  ER_DIAGRAM.md
│   ├── SECURITY.md  DEPLOYMENT.md  FOLDER_STRUCTURE.md
│   ├── TROUBLESHOOTING.md  FUTURE_IMPROVEMENTS.md
│
├── backend/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/
│       ├── main/java/com/oj/judge/
│       │   ├── OnlineJudgeApplication.java
│       │   ├── common/        # dto, exception, util
│       │   ├── config/        # security, openapi, redis, rabbitmq, jackson, async, bootstrap
│       │   ├── security/      # jwt, filter, principal, entrypoints, SecurityUtils
│       │   ├── auth/          # controller, service, dto, entity, repository
│       │   ├── user/          # controller, service, dto, entity, repository, mapper
│       │   ├── problem/       # controller, service, dto, entity, repository, mapper
│       │   ├── language/      # controller, service, dto, entity, repository
│       │   ├── submission/    # controller, service, dto, entity, repository, mapper, messaging
│       │   ├── contest/       # controller, service, dto, entity, repository, mapper
│       │   ├── leaderboard/   # controller, service, dto, entity, repository
│       │   ├── dashboard/     # controller, service, dto
│       │   └── admin/         # controller, service, dto
│       ├── main/resources/
│       │   ├── application.yml  application-dev.yml  application-prod.yml
│       │   └── db/migration/    # V1__init_schema.sql, V2__seed_data.sql
│       └── test/java/com/oj/judge/   # service unit tests (JUnit 5 + Mockito)
│
├── judge-worker/
│   ├── pom.xml
│   ├── Dockerfile
│   ├── sandbox/               # Dockerfile.cpp/java/python + build-images.sh
│   └── src/
│       ├── main/java/com/oj/worker/
│       │   ├── WorkerApplication.java
│       │   ├── config/        # JudgeProperties, WorkerRabbitConfig
│       │   ├── model/         # job/result/verdict/outcome records
│       │   ├── executor/      # ProcessRunner, SandboxExecutor, DockerSandboxExecutor
│       │   ├── service/       # JudgeService, OutputComparator
│       │   └── messaging/     # JobConsumer, ResultPublisher
│       ├── main/resources/application.yml
│       └── test/java/com/oj/worker/  # OutputComparatorTest, JudgeServiceTest
│
└── frontend/
    ├── package.json  vite.config.ts  tailwind.config.js  tsconfig.json
    ├── Dockerfile  nginx.conf  index.html
    └── src/
        ├── main.tsx  App.tsx  index.css
        ├── api/        # client (axios+refresh), endpoints
        ├── context/    # AuthContext
        ├── components/  # Navbar, ProtectedRoute, CodeEditor, Badge, Loader, Pagination
        ├── pages/       # Landing, Login, Signup, ForgotPassword, ProblemList, ProblemDetail,
        │                #  Submissions, SubmissionDetail, Contests, ContestDetail, Leaderboard,
        │                #  Dashboard, Profile, Settings, NotFound
        │   └── admin/   # AdminDashboard, AdminOverview, AdminUsers, AdminProblems, AdminContests
        ├── types/       # shared TypeScript models
        └── utils/       # format, templates
```
