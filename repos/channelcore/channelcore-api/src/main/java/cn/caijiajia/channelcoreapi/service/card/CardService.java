package cn.caijiajia.channelcoreapi.service.card;

import cn.caijiajia.channelcoreapi.constants.card.DefaultCardType;
import cn.caijiajia.channelcoreapi.domain.card.BindDefaultDebitCardBO;
import cn.caijiajia.channelcoreapi.repository.BindCardRecordRepository;
import cn.caijiajia.channelcoreapi.repository.CardOperationRecordRepository;
import cn.caijiajia.channelcoreapi.repository.UserRepository;
import cn.caijiajia.channelcoreapi.repository.po.BindCardRecord;
import cn.caijiajia.channelcoreapi.repository.po.CardOperationRecord;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * <pre>
 * 卡相关服务类
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/17
 */
@Slf4j
@Service("apiCardService")
@Setter
public class CardService {

    @Autowired
    private BindCardRecordRepository bindCardRecordRepository;
    @Autowired
    protected ChannelConfigService channelConfigService;
    @Autowired
    private CardOperationRecordRepository cardOperationRecordRepository;
    @Autowired
    private UserRepository userRepository;


    /**
     * 保存卡操作记录
     *
     * @param cardOperationRecord 卡操作对象
     */
    public void saveCardOperationRecord(CardOperationRecord cardOperationRecord) {
        cardOperationRecordRepository.save(cardOperationRecord);
    }

    /**
     * 保存无码绑卡申请记录
     *
     * @param bindCardRecord 绑卡记录
     */
    public void saveBindCardRecord(BindCardRecord bindCardRecord) {
        bindCardRecordRepository.save(bindCardRecord);
    }

    /**
     * 根据id更新绑卡记录
     *
     * @param updateBindCard 更新绑卡记录
     */
    public void updateBindCardRecordByPrimaryKey(BindCardRecord updateBindCard) {
        bindCardRecordRepository.updateByPrimaryKey(updateBindCard);
    }

    /**
     * 更新user_mapping默认卡信息
     *
     * @param defaultCardBO 默认卡BO
     */
    public void updateUserMappingDefaultCard(BindDefaultDebitCardBO defaultCardBO) {
        UserMapping userMapping = userRepository.findByChannelAndUidWithoutNull(defaultCardBO.getChannel(), defaultCardBO.getUid());
        Optional.ofNullable(userMapping).ifPresent(user -> {
            UserMapping updateMapping = new UserMapping();
            updateMapping.setId(user.getId());
            if (DefaultCardType.LEND.equals(defaultCardBO.getDefaultCardType())) {
                updateMapping.setLastLendCard(defaultCardBO.getBankCardNo());
            }
            if (DefaultCardType.REPAY.equals(defaultCardBO.getDefaultCardType())) {
                updateMapping.setLastRepayCard(defaultCardBO.getBankCardNo());
            }
            updateMapping.setUpdatedAt(LocalDateTime.now());
            userRepository.updateByPrimaryKey(updateMapping);
        });
    }

    /**
     * 更新用户uid
     *
     * @param uid    用户uid
     * @param idList 绑卡主键ID
     */
    public void updateUidByPrimaryKey(String uid, List<Long> idList) {
        bindCardRecordRepository.updateUidByPrimaryKey(uid, idList);
    }

}
