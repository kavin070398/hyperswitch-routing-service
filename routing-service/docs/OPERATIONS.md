# Operations

## Build

```bash
mvn test
```

## Run

```bash
mvn spring-boot:run
```

## Health

```bash
curl http://localhost:8080/actuator/health
```

## Configuration

```yaml
routing:
  dynamic:
    success-rate-enabled: true
    elimination-enabled: true
    contract-enabled: true
  eligibility:
    require-active-mca: true
```

## Production Checklist

- Replace in-memory repositories with durable adapters.
- Add authenticated API access.
- Add tenant-aware cache keys.
- Persist routing traces or publish them to an event stream.
- Back dynamic scores with Redis or a scoring service.
- Populate connector capability data from connector metadata.
- Add migration scripts for routing algorithm storage.
- Add contract tests against known Hyperswitch routing fixtures.
