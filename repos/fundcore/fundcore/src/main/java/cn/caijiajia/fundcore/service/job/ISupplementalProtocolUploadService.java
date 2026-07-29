package cn.caijiajia.fundcore.service.job;

import cn.caijiajia.fundcore.bo.fundcorebo.CommonContractAndImageBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.domain.StageOrder;

/**
 * 补充协议上传服务
 *
 * @author huchen
 * @date 2025/08/11
 */
public interface ISupplementalProtocolUploadService {

    /**
     * 处理参数
     *
     * @param lendProcessParam lendProcessParam
     * @param stageOrder 订单表
     */
    void processParam(LendProcessParam lendProcessParam, StageOrder stageOrder, CommonContractAndImageBo commonContractAndImageBo);

    /**
     * 获取资方名称
     *
     * @return {@link String }
     */
    String getName();
}
