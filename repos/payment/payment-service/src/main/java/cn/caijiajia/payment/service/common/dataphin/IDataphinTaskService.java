package cn.caijiajia.payment.service.common.dataphin;

import cn.caijiajia.payment.domain.bo.common.dataphin.ExecDataPhinTaskInput;
import cn.caijiajia.payment.domain.bo.common.dataphin.ExecDataPhinTaskOutput;

public interface IDataphinTaskService {

    ExecDataPhinTaskOutput execDataphinTask(ExecDataPhinTaskInput execDataPhinTaskInput);

}
