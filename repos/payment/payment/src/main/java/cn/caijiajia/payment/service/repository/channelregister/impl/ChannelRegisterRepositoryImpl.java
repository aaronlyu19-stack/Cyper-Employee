package cn.caijiajia.payment.service.repository.channelregister.impl;

import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.repository.dto.ChannelRegister;
import cn.caijiajia.payment.repository.dto.ChannelRegisterExample;
import cn.caijiajia.payment.repository.master.ChannelRegisterMapper;
import cn.caijiajia.payment.service.repository.channelregister.IChannelRegisterRepository;
import cn.caijiajia.payment.service.repository.channelregister.bo.ChannelRegisterInfo;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayPropertyValidator;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @author liMingLiang
 * @date 2019-01-18
 */
@Service
public class ChannelRegisterRepositoryImpl implements IChannelRegisterRepository {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ChannelRegisterMapper mapper;

    @Autowired
    private PayPropertyValidator validator;

    @Override
    public String safetyChannelUserIdByRegisterSuccessful(String uid, CreditCardPayChannel channel) {
        return getRegisterSuccessfulInfo(uid, channel)
            .map(ChannelRegisterInfo::getChannelUserId)
            .orElseThrow(() -> PayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCodeEnum.CHANNEL_CUSTOMER_ID_NOT_FOUND, uid + "" + channel));
    }

    @Override
    public Optional<ChannelRegisterInfo> getRegisterSuccessfulInfo(String uid, CreditCardPayChannel channel) {
        Args.notBlank(uid, "uid");
        Args.notNull(channel, "thirdPartyChannel");

        ChannelRegisterExample example = new ChannelRegisterExample();
        example.createCriteria()
            .andUidEqualTo(uid)
            .andThirdPartyChannelEqualTo(channel.name())
            .andStatusEqualTo(TransResultStatus.SUCCESS.name());
        List<ChannelRegister> registerList = mapper.selectByExample(example);
        if (CollectionUtils.isEmpty(registerList)) {
            return Optional.empty();
        }
        ChannelRegisterInfo info = modelMapper.map(registerList.get(0), ChannelRegisterInfo.class);
        Args.notBlank(info.getChannelUserId(), "channelUserId");

        info.setExtraInfo(JSON.parseObject(registerList.get(0).getExtraInfo(), ChannelRegisterInfo.ExtraInfo.class));
        return Optional.of(info);
    }

    @Override
    public void updateRegisterInfo(ChannelRegisterInfo info) {
        validator.validate(info);

        refreshChannelRegister(info);
        ChannelRegister channelRegister = modelMapper.map(info, ChannelRegister.class);
        channelRegister.setExtraInfo(JSON.toJSONString(info.fetchExtraInfo()));
        ChannelRegisterExample example = new ChannelRegisterExample();
        example.createCriteria().andUidEqualTo(info.getUid()).andThirdPartyChannelEqualTo(info.getThirdPartyChannel().name());
        List<ChannelRegister> registerList = mapper.selectByExample(example);
        if (CollectionUtils.isEmpty(registerList)) {
            channelRegister.setCreateBy(PaymentConstants.SERVICE_NAME);
            channelRegister.setUpdateBy(PaymentConstants.SERVICE_NAME);
            try {
                mapper.insertSelective(channelRegister);
            } catch (DuplicateKeyException e) {
                throw PayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCodeEnum.PAF_DUPLICATE_KEY_CHANNEL_REGISTER, e.getMessage());
            }
        } else {
            channelRegister.setUpdateBy(PaymentConstants.SERVICE_NAME);
            int count = mapper.updateByExampleSelective(channelRegister, example);
            if (count <= 0) {
                throw PayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCodeEnum.DATA_TABLE_UPDATED_NOT_AFFECT_LINES, "表: ChannelRegister; info: " + JSON.toJSONString(info));
            }
        }
    }

    private void refreshChannelRegister(ChannelRegisterInfo channelRegister) {
        channelRegister.setTransCode(StringUtils.left(channelRegister.getTransCode(), 64));
        channelRegister.setTransMessage(StringUtils.left(channelRegister.getTransMessage(), 255));
    }
}
