package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.settle.resolve;

import java.util.Date;
import java.util.List;

/**
 * Created by huangshimin on 2021-06-04.
 */
public interface ISettleFileResolveService {

    /**
     * 查询需要申请结清证明的文件
     * @return List<StageOrderNo>
     */
    List<String> getStageOrder(Date date);
}
