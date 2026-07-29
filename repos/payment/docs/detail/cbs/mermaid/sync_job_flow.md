```mermaid
sequenceDiagram
    participant Job as CbsSyncJob
    participant SyncService as CbsSyncService
    participant Channel as CbsBankDataChannel
    participant Adaptor as PayGatewayAdaptor
    participant Gateway as 网关服务
    participant DataService as CbsDataService
    participant Mapper as CbsCnapsInfoMapper
    participant DB as cbs_cnaps_info

    Note over Job: 定时任务触发
    Job->>Job: 解析externalData获取Job参数
    Note right of Job: channelType, pageSize, maxLoop
    Job->>SyncService: executeSync(params)

    SyncService->>SyncService: 初始化lastId=0, loopCount=0

    loop 循环查询(loopCount < maxLoop)
        SyncService->>SyncService: 构建CbsChannelQueryRequest
        Note right of SyncService: channel, lastId, limit
        SyncService->>Channel: queryData(request)

        Channel->>Channel: 构建CbsSyncRequest
        Note right of Channel: lastId, limit
        Channel->>Channel: 序列化为JSON
        Channel->>Adaptor: sendMsg(channel, CBS_SYNC, reqJson, clazz)

        Adaptor->>Adaptor: 获取interfaceId和appId配置
        Adaptor->>Adaptor: 构建GateWayMessageRequest
        Adaptor->>Gateway: transmissionSendService.send()
        Gateway-->>Adaptor: 返回GateWayMessageResponse
        Adaptor->>Adaptor: 解析响应JSON
        Adaptor-->>Channel: 返回CbsSyncResponse

        alt response为null或result=false
            Channel->>Channel: 记录错误日志
            Channel-->>SyncService: 返回错误响应
            SyncService->>SyncService: 抛出异常
            SyncService-->>Job: 同步失败
            Job-->>Scheduler: 返回失败结果
        else response.data为空
            Channel-->>SyncService: 返回空列表
            Note over SyncService: 查询完毕,退出循环
        else 查询成功
            Channel-->>SyncService: 返回数据列表
            SyncService->>DataService: batchSaveOrUpdate(dataList, channelType)

            DataService->>DataService: 初始化insertList

            loop 遍历数据列表
                DataService->>DataService: convertToEntity(item)
                alt 数据转换失败
                    DataService->>DataService: 记录警告日志,跳过该条
                else 数据转换成功
                    DataService->>Mapper: selectByCnapsCode(cnapsCode)
                    Mapper->>DB: SELECT查询
                    DB-->>Mapper: 返回查询结果
                    Mapper-->>DataService: 返回existing记录

                    alt 记录存在
                        DataService->>DataService: 设置entity.id=existing.id
                        alt modifyType=DELETE
                            DataService->>DataService: 设置is_deleted=1
                        end
                        DataService->>Mapper: updateByPrimaryKey(entity)
                        Mapper->>DB: UPDATE更新记录
                        DataService->>DataService: successCount++
                    else 记录不存在
                        alt modifyType=DELETE
                            DataService->>DataService: 设置is_deleted=1
                        end
                        DataService->>DataService: 加入insertList
                    end
                end
            end

            alt insertList不为空
                DataService->>Mapper: batchInsert(insertList)
                Mapper->>DB: 批量INSERT
                DB-->>Mapper: 返回插入条数
                Mapper-->>DataService: 返回insertCount
                DataService->>DataService: successCount += insertCount
            end

            DataService-->>SyncService: ���回successCount
            SyncService->>SyncService: totalCount += successCount
            SyncService->>SyncService: 更新lastId为当前批次最大id
            SyncService->>SyncService: loopCount++

            alt dataList.size < pageSize
                Note over SyncService: 已到最后一批,退出循环
            end
        end
    end

    alt loopCount >= maxLoop
        SyncService->>SyncService: 记录警告日志
        Note right of SyncService: 达到最大循环次数
    end

    SyncService-->>Job: 返回totalCount
    Job->>Job: 记录同步成功日志
    Job-->>Scheduler: 返回成功结果

    Note over Job: 同步完成
```
