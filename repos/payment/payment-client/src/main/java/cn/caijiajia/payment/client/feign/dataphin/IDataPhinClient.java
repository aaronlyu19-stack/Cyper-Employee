package cn.caijiajia.payment.client.feign.dataphin;

import cn.caijiajia.payment.client.wrapper.dataphin.CloseDPTaskRequest;
import cn.caijiajia.payment.client.wrapper.dataphin.CloseDPTaskResponse;
import cn.caijiajia.payment.client.wrapper.dataphin.QueryDPTaskExecLogRequest;
import cn.caijiajia.payment.client.wrapper.dataphin.QueryDPTaskExecLogResponse;
import cn.caijiajia.payment.client.wrapper.dataphin.QueryDPTaskResultReponse;
import cn.caijiajia.payment.client.wrapper.dataphin.QueryDPTaskResultRequest;
import cn.caijiajia.payment.client.wrapper.dataphin.SubmitDPTaskRequest;
import cn.caijiajia.payment.client.wrapper.dataphin.SubmitDPTaskResponse;

public interface IDataPhinClient {

    SubmitDPTaskResponse submitTask(SubmitDPTaskRequest submitDPTaskRequest);

    QueryDPTaskExecLogResponse queryTaskExecLog(QueryDPTaskExecLogRequest queryDPTaskExecLogRequest);

    QueryDPTaskResultReponse queryTaskResult(QueryDPTaskResultRequest queryDPTaskResultRequest);

    CloseDPTaskResponse closeTask(CloseDPTaskRequest closeDPTaskRequest);


}
