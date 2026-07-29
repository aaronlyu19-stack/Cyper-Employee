package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.access.AccessStatus;
import cn.caijiajia.channelcoreapi.constants.access.AccessWay;
import cn.caijiajia.channelcoreapi.constants.card.BindCardScene;
import cn.caijiajia.channelcoreapi.constants.card.CardTypeEnum;
import cn.caijiajia.channelcoreapi.constants.card.SignStatus;
import cn.caijiajia.channelcoreapi.repository.po.BindCardRecord;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.Objects;

/**
 * 绑卡记录转换器
 *
 * @author wangtaotao
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {BindCardScene.class, Objects.class},
        uses = CommonMapping.class)
public interface BindCardRecordMapper {
    BindCardRecordMapper INSTANCE = Mappers.getMapper(BindCardRecordMapper.class);

    /**
     * bindCardRecord 转换 bindCard
     * id不转换
     *
     * @param bindCardRecord bindCardRecord
     * @return bindCard
     */
    @Mappings({
            @Mapping(target = "serial", source = "requestSerial"),
            @Mapping(target = "channel", source = "channel"),
            @Mapping(target = "cuid", source = "cuid"),
            @Mapping(target = "uid", source = "uid"),
            @Mapping(target = "mobile", source = "mobile"),
            @Mapping(target = "idNo", source = "idNo"),
            @Mapping(target = "name", source = "name"),
            @Mapping(target = "bankCardNo", source = "bankCardNo"),
            @Mapping(target = "cardId", source = "cardId"),
            @Mapping(target = "assetBank", source = "assetBank", defaultValue = "PAYMENT"),
            @Mapping(target = "busType", source = "businessType"),
            @Mapping(target = "transSerial", source = "transSerial"),
            @Mapping(target = "thirdOrderNo", source = "channelLendSerial"),
            @Mapping(target = "repaySerial", source = "channelRepaySerial"),
            @Mapping(target = "createdAt", source = "createdAt"),
            @Mapping(target = "updatedAt", source = "updatedAt"),
            @Mapping(target = "signNum", constant = "1"),
            @Mapping(target = "cardType", expression = "java(mapCardType(bindCardRecord.getCardType()))"),
            @Mapping(target = "signStatus", expression = "java(mapSignStatus(bindCardRecord.getSignStatus()))"),
            @Mapping(target = "lendScene", expression = "java(bindCardRecord != null && Objects.equals(bindCardRecord.getBindCardScene(), BindCardScene.PRE_LEND) ? BindCardScene.PRE_LEND.name() : null)"),
    })
    @BeanMapping(ignoreByDefault = true)
    BindCard bindCardRecordToBindCard(BindCardRecord bindCardRecord);

    /**
     * bindCardRecord 转换 bindCard
     *
     * @param bindCard       bindCard
     * @param bindCardRecord bindCardRecord
     */
    @InheritConfiguration(name = "bindCardRecordToBindCard")
    void updateBindCard(@MappingTarget BindCard bindCard, BindCardRecord bindCardRecord);

    /**
     * 卡类型转换
     *
     * @param cardType cardType
     * @return String
     */
    default String mapCardType(CardTypeEnum cardType) {
        if (cardType != null) {
            return cardType.name();
        }
        return null;
    }

    /**
     * 签约状态转换
     *
     * @param signStatus signStatus
     * @return String
     */
    default String mapSignStatus(SignStatus signStatus) {
        if (SignStatus.S.equals(signStatus)) {
            return Indicator.Y.name();
        }
        return Indicator.N.name();
    }

    /**
     * accessWay 转换为 string
     *
     * @param accessWay accessWay
     * @return String
     */
    default String mapAccessWay(AccessWay accessWay) {
        if (accessWay != null) {
            return accessWay.name();
        }
        return AccessWay.ONLINE.name();
    }

    /**
     * accessStatus 转换为 string
     *
     * @param accessStatus accessStatus
     * @return String
     */
    default String mapAccessStatus(AccessStatus accessStatus) {
        if (accessStatus != null && !AccessStatus.INIT.equals(accessStatus)) {
            return accessStatus.name();
        }
        return null;
    }
}