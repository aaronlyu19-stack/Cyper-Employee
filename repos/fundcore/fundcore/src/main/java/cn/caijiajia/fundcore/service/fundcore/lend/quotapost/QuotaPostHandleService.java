package cn.caijiajia.fundcore.service.fundcore.lend.quotapost;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;

/**
 * 支用接口成功后处理
 *
 * @author 胡彪
 * @date 2020-03-19
 */
public interface QuotaPostHandleService {

    ProcessResult handle(LendTransBo bo);
}
