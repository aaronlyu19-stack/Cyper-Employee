package cn.caijiajia.channelcore.openapi.service.ksjq;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyFile;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.FileTypeEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.openapi.service.ImgFileTransferService;
import cn.caijiajia.channelcore.openapi.service.ksqb.KsqbBeforeCreditSubmitServiceImpl;
import cn.caijiajia.channelcore.service.common.credit.ICreditSubmitService;
import cn.caijiajia.channelcore.service.consts.ImageTypeEnum;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;


/**
 * 进件上传文件
 *
 */
@Slf4j
@Service
@Profile(value = {"prod", "pre", "sit"})
public class KsjqBeforeCreditSubmitServiceImpl extends KsqbBeforeCreditSubmitServiceImpl {

    @Override
    public String getCreditChannel() {
        return SystemConstant.KSJQ_ROUTENAME;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        log.info("KsjqBeforeCreditSubmitServiceImpl start");
    }


}
