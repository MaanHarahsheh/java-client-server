# Http request sequence diagram

```mermaid
sequenceDiagram
    participant C as DBclient
    participant S as DBserver
    participant H as ClientHandler
    C->>S: TCP connection
    S->>H: Start handler thread for accepted socket
    C->>H: HTTP request line, headers and optional body
    H->>H: Parse method and path, dispatch operation
    H-->>C: HTTP status, text/plain body
```
