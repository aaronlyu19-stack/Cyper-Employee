package cn.caijiajia.channelcore.components.service.notify;


import cn.caijiajia.channelcore.components.domain.credit.*;
import cn.caijiajia.channelcore.components.domain.file.FileInfo;
import cn.caijiajia.channelcore.components.domain.file.FileInfoBo;
import cn.caijiajia.channelcore.components.domain.limit.AccountAdjustBO;
import cn.caijiajia.channelcore.components.domain.limit.CreditLimitBO;
import cn.caijiajia.channelcore.components.domain.user.*;
import cn.caijiajia.channelcore.components.service.contract.ContractConverter;
import cn.caijiajia.channelcore.components.service.credit.CreditMapper;
import cn.caijiajia.channelcore.components.service.credit.CreditQueryResultMapper;
import cn.caijiajia.channelcore.components.service.credit.CreditSupplementMapper;
import cn.caijiajia.channelcore.components.service.credit.CreditSyncResultMapper;
import cn.caijiajia.channelcore.components.service.limit.LimitIntegrationService;
import cn.caijiajia.channelcore.constants.enums.ApplyResultEnum;
import cn.caijiajia.channelcore.constants.enums.CreditApplyEducationEnum;
import cn.caijiajia.channelcore.constants.enums.FileTypeEnum;
import cn.caijiajia.channelcore.constants.enums.SubmitStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.repository.entity.UserApply;
import cn.caijiajia.channelcore.repository.entity.UserApplyLog;
import cn.caijiajia.channelcore.req.CreditApplyRequest;
import cn.caijiajia.channelcore.req.CreditSupplementRequest;
import cn.caijiajia.channelcore.req.QueryCreditResultReq;
import cn.caijiajia.channelcore.req.SyncAuditResultReq;
import cn.caijiajia.channelcore.resp.BaseResp;
import cn.caijiajia.channelcore.resp.ChannelResp;
import cn.caijiajia.channelcore.resp.CreditApplyResponse;
import cn.caijiajia.channelcore.resp.QueryCreditResponse;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.customercenter.base.enums.ContactRelationEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.tradengine.apply.common.bo.*;
import cn.caijiajia.tradengine.apply.common.constant.ApplyEducationEnum;
import cn.caijiajia.tradengine.apply.common.constant.ApplyMarriageEnum;
import cn.caijiajia.tradengine.apply.common.req.ApplyAuthReq;
import cn.caijiajia.tradengine.apply.common.req.ApplyReq;
import cn.caijiajia.tradengine.apply.common.req.CustomerSupplementReq;
import cn.caijiajia.tradengine.apply.common.resp.ApplyResp;
import cn.hutool.core.util.EnumUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.components.common.ChannelApiTemplateService.CHAR_ENCODING;

/**
 * @author xiayu
 */
@Service
public class NotifyConverter {


  /**
   * 构建渠道结果
   * @param baseResp baseResp
   * @return ChannelResp
   */
  public ChannelResp buildChannelResp(BaseResp baseResp) {
    return new ChannelResp()
            .setCode(baseResp.getCode())
            .setMessage(baseResp.getMsg())
            .setData(JSON.toJSONString(baseResp))
            .setVersion("1.0.0")
            .setCharSet(CHAR_ENCODING)
            .setTransDate(DateUtil.convertStandardString(new Date()));
  }
}
