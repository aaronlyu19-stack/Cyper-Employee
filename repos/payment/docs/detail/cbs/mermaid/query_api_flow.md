```mermaid
sequenceDiagram
    participant Client as 外部调用方
    participant Controller as CbsController
    participant Service as CbsQueryService
    participant DB as cbs_cnaps_info

    Client->>Controller: GET /cbs/cnaps/query
    Note over Client: 请求参数: lastId, limit

    Controller->>Controller: 参数校验
    alt 参数校验失败
        Controller-->>Client: 返回错误(参数非法)
    end

    Controller->>Service: queryCnapsData(lastId, limit)

    Service->>Service: 处理limit参数
    Note over Service: limit<0按0处理<br/>不传默认1000<br/>limit>10000按10000处理

    Service->>DB: SELECT * FROM cbs_cnaps_info<br/>WHERE id > lastId<br/>AND is_deleted = 0<br/>ORDER BY id ASC<br/>LIMIT limit

    DB-->>Service: 返回数据列表

    Service->>Service: 数据转换为响应DTO
    Service-->>Controller: 返回查询结果

    Controller-->>Client: 返回成功响应
    Note over Client: 响应包含数据列表<br/>客户端使用最大id作为下次lastId
```
