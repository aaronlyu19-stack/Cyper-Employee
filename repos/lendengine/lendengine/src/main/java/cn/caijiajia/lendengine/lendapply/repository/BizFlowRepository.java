package cn.caijiajia.lendengine.lendapply.repository;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.domain.BfFlowInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowKeyEnum;
import cn.caijiajia.lendengine.lendapply.repository.dto.LeBfFlowInfo;
import cn.caijiajia.lendengine.lendapply.repository.util.LeBfFlowInfoUtils;
import cn.caijiajia.lendengine.lendapply.service.middleware.validator.LendPropertyValidator;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.mapper.LeBizFlowMapper;
import cn.caijiajia.lendengine.util.Args;
import cn.caijiajia.lendengine.util.EnumUtils;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * @author limingliang
 */
@Slf4j
@Repository
public class BizFlowRepository {

    @Autowired
    private LeBizFlowMapper leBizFlowMapper;

    @Autowired
    private BfFlowInfoMapper bfFlowInfoMapper;

    @Autowired
    private LendPropertyValidator validator;

    private static LeBfFlowInfo convert(BfFlowInfo bfFlowInfo) {
        if (bfFlowInfo == null) {
            return null;
        }
        LeBfFlowInfo info = new LeBfFlowInfo();
        info.setBizSerial(bfFlowInfo.getBizSerial());
        info.setBizKey(bfFlowInfo.getBizKey());
        info.setExecStatus(EnumUtils.safetyConvert(BizFlowStatus.class, bfFlowInfo.getExecStatus()));
        return info;
    }

    /**
     * 按业务流水号找业务流信息
     */
    public Optional<LeBfFlowInfo> selectOneNoException(BizFlowKeyEnum bizFlowKey, String bizSerial) {
        try {
            return selectOne(bizFlowKey, bizSerial);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("查找bizFlow记录时发生未知异常", bizFlowKey, bizSerial));
            return Optional.empty();
        }
    }

    public Optional<LeBfFlowInfo> selectOne(BizFlowKeyEnum bizFlowKey, String bizSerial) {
        Args.notNull(bizFlowKey, "bizFlowKey");
        Args.notNull(bizSerial, "bizSerial");

        BfFlowInfoExample example = new BfFlowInfoExample();
        example.createCriteria()
                .andBizSerialEqualTo(bizSerial);

        List<BfFlowInfo> list = bfFlowInfoMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(list)) {
            return Optional.empty();
        }
        Optional<LeBfFlowInfo> optional = list.stream().map(BizFlowRepository::convert).findAny();
        optional.ifPresent(item -> validator.validate(item));
        return optional;
    }
}
