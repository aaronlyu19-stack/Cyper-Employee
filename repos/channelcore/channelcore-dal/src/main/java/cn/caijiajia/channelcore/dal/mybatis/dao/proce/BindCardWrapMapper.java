package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import cn.caijiajia.channelcore.dal.mybatis.dao.BindCardMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface BindCardWrapMapper extends BindCardMapper {
    @Select({
            "select * from `bus_bind_card`",
            "where `cuid` = #{cuid,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR} and `bank_card_no` = #{bankCardNo,jdbcType=VARCHAR} order by id desc limit 1"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.BindCardMapper.BaseResultMap")
    BindCard queryByCuidAndChannelAndCardNo(@Param("cuid") String cuid, @Param("channel") String channel, @Param("bankCardNo") String bankCardNo);

    @Select({
            "select * from `bus_bind_card`",
            "where `cuid` = #{cuid,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR} and `bank_card_no` = #{bankCardNo,jdbcType=VARCHAR} and `asset_bank` = #{assetBank,jdbcType=VARCHAR} order by id desc limit 1"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.BindCardMapper.BaseResultMap")
    BindCard queryByCuidAndChannelAndCardNoAndAssetBank(@Param("cuid") String cuid, @Param("channel") String channel, @Param("bankCardNo") String bankCardNo, @Param("assetBank") String assetBank);

    @Select({
            "select * from `bus_bind_card` ",
            "where `cuid` = #{cuid,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR} and `card_type` = #{cardType,jdbcType=VARCHAR}  and sign_status=#{signStatus} ",
            " limit 1000"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.BindCardMapper.BaseResultMap")
    List<BindCard> getUserCards(@Param("cuid") String cuid, @Param("channel") String channel, @Param("cardType") String cardType, @Param("signStatus") String signStatus);

    @Select({
            "select * from `bus_bind_card` ",
            "where `uid` = #{uid,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR} and `card_type` = #{cardType,jdbcType=VARCHAR}  and sign_status=#{signStatus} ",
            " limit 1000"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.BindCardMapper.BaseResultMap")
    List<BindCard> getUserCardsByUid(@Param("uid") String uid, @Param("channel") String channel, @Param("cardType") String cardType, @Param("signStatus") String signStatus);

    @Select({
            "select * from `bus_bind_card` ",
            "where `cuid` = #{cuid,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR} and `card_type` = #{cardType,jdbcType=VARCHAR} ",
            " limit 1000"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.BindCardMapper.BaseResultMap")
    List<BindCard> findBindCardByCidAndChannelAndCardType(@Param("cuid") String cuid, @Param("channel") String channel, @Param("cardType") String cardType);

    @Select({
            "<script>" +
                    "select * " +
                    "from bus_bind_card " +
                    "where  channel = #{channel} " +
                    "<if test=\"cuid !=null and cuid!=''\"> " +
                    " and cuid=#{cuid} " +
                    "</if> " +
                    "and serial = #{serial} " +
                    " order by id desc limit 1 " +
                    "</script>",
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.BindCardMapper.BaseResultMap")
    BindCard getCardBySerial(@Param("channel") String channel, @Param("cuid") String cuid, @Param("serial") String serial);

    @Select({
            "<script>" +
                    "select * " +
                    "from bus_bind_card " +
                    "where  channel = #{channel} " +
                    " and cuid=#{cuid} " +
                    "and serial = #{serial} " +
                    "and sign_status = #{signStatus} " +
                    " order by id desc limit 1 " +
                    "</script>",
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.BindCardMapper.BaseResultMap")
    BindCard getCardBySerialStatus(@Param("channel") String channel, @Param("cuid")
            String cuid, @Param("serial") String serial, @Param("signStatus") String signStatus);


    @Select({
            "select * from bus_bind_card where channel = #{channel,jdbcType=VARCHAR} and bank_card_no = #{bankCardNo,jdbcType=VARCHAR} order by id desc"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.BindCardMapper.BaseResultMap")
    List<BindCard> findAllByBankCnAndChannelDESC(@Param("channel") String channel, @Param("bankCardNo") String bankCardNo);

    @Select({
            " select * from bus_bind_card where channel = #{channel,jdbcType=VARCHAR} "
                    + "  and bank_card_no = #{bankCardNo,jdbcType=VARCHAR} and serial = #{serial,jdbcType=VARCHAR} order by updated_at desc"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.BindCardMapper.BaseResultMap")
    List<BindCard> findAllByBankCnAndChannelAndSerialOrderByUpDesc(@Param("channel") String channel,
                                                                   @Param("bankCardNo") String bankCardNo, @Param("serial") String serial);

    @Select({
            " select * from bus_bind_card where channel = #{channel} and cuid = #{cuid} and bank_card_no = #{bankCardNo} "
                    + " and sign_status = 'N' order by updated_at desc limit 1 "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.BindCardMapper.BaseResultMap")
    BindCard findOneByChanAndCidAndBankCnIsNotSignOrderByUpDesc(@Param("channel") String channel,
                                                                @Param("cuid") String cuid, @Param("bankCardNo") String bankCardNo);

    @Select({
            "select * from bus_bind_card where cuid = #{cuid} and channel = #{channel} and bank_card_no = #{bankCardNo} order by id asc limit 1"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.BindCardMapper.BaseResultMap")
    BindCard findOneByChanAndCidAndBankCnOrderByIdAsc(@Param("cuid") String cuid, @Param("channel") String channel, @Param("bankCardNo") String bankCardNo);

    @Select({
            "select * from `bus_bind_card`",
            "where `cuid` = #{cuid,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR} " +
                    "and `asset_bank` = #{assetBank,jdbcType=VARCHAR} and sign_status=#{signStatus,jdbcType=VARCHAR} order by id desc limit 1"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.BindCardMapper.BaseResultMap")
    BindCard queryByCuidAndChannelAndAssetBankAndSignStatus(@Param("channel") String channel, @Param("cuid") String cuid,
                                                            @Param("assetBank") String assetBank, @Param("signStatus") String signStatus);

    @Select({
            "select * from `bus_bind_card`",
            "where `cuid` = #{cuid,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR} " +
                    "and sign_status=#{signStatus,jdbcType=VARCHAR} order by id desc limit 1"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.BindCardMapper.BaseResultMap")
    BindCard queryByCuidAndChannelAndSignStatus(@Param("channel") String channel, @Param("cuid") String cuid, @Param("signStatus") String signStatus);

    @Select({
            "select * from `bus_bind_card`",
            "where `cuid` = #{cuid,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR} and `card_id` = #{bankCardId,jdbcType=VARCHAR} order by id desc limit 1"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.BindCardMapper.BaseResultMap")
    BindCard queryByCuidAndChannelAndCardId(@Param("cuid") String cuid, @Param("channel") String channel, @Param("bankCardId") String bankCardId);

    @Select({
            "select * from `bus_bind_card`",
            "where sign_status = 'N' and `cuid` = #{cuid,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR} and `card_id` = #{bankCardId,jdbcType=VARCHAR} order by id desc limit 1"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.BindCardMapper.BaseResultMap")
    BindCard queryUnSignByCuidAndChannelAndCardId(@Param("cuid") String cuid, @Param("channel") String channel, @Param("bankCardId") String bankCardId);

    @Select({
            "select * from `bus_bind_card`",
            "where sign_status = 'Y' and asset_bank = 'PAYMENT' and `cuid` = #{cuid,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR} order by id desc limit 1"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.BindCardMapper.BaseResultMap")
    BindCard querySignPaymentByCuidAndChannel(@Param("cuid") String cuid, @Param("channel") String channel);

    @Select({
            "select *  from `bus_bind_card`",
            "where `channel` = #{channel,jdbcType=VARCHAR} and DATE_FORMAT(updated_at,'%Y%m%d')= #{batchNo,jdbcType=VARCHAR} " +
                    "and `asset_bank` = #{assetBank,jdbcType=VARCHAR} and sign_status=#{signStatus,jdbcType=VARCHAR} "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.BindCardMapper.BaseResultMap")
    List<BindCard> queryBindCardsByChannelAndBatchNo(@Param("channel") String channel,
                                                     @Param("batchNo") String batchNo,
                                                     @Param("assetBank") String assetBank,
                                                     @Param("signStatus") String status);

    @Select({
            "select *  from `bus_bind_card`",
            "where `uid` = #{uid,jdbcType=VARCHAR} order by id desc"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.BindCardMapper.BaseResultMap")
    List<BindCard> queryBindCardsByUid(@Param("uid") String uid);

    @Update({
            "update `bus_bind_card` set `name` = #{name,jdbcType=VARCHAR}",
            "where `id` = #{id,jdbcType=BIGINT}"
    })
    void updateNameById(@Param("id") Long id, @Param("name") String name);

    @Select({
            "select *  from `bus_bind_card`",
            "where `cuid` = #{cuid,jdbcType=VARCHAR}  and `channel` = #{channel,jdbcType=VARCHAR} " +
                    "and `card_id` = #{cardId,jdbcType=VARCHAR} and `asset_bank` = #{assetBank,jdbcType=VARCHAR} " +
                    "and sign_status=#{signStatus,jdbcType=VARCHAR} "
    })
    BindCard queryByCuidAndChannelAndCardIdAndAsseBankAndSignStatus(@Param("cuid") String cuid, @Param("channel") String channel,
                                                                    @Param("cardId") String cardId, @Param("assetBank") String assetBank,
                                                                    @Param("signStatus") String signStatus);

    @Delete({
            "delete from `bus_bind_card`",
            "where `uid` =#{uid,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR}"
    })
    void deleteByUidAndChannel(@Param("uid")String uid, @Param("channel")String channel);

    @Select({
            "select * from `bus_bind_card`",
            "where `cuid` = #{cuid,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR} and `bank_card_no` = #{bankCardNo,jdbcType=VARCHAR}"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.BindCardMapper.BaseResultMap")
    List<BindCard> queryListByCuidAndChannelAndCardNo(@Param("cuid") String cuid, @Param("channel") String channel, @Param("bankCardNo") String bankCardNo);

    @Update({
            "update `bus_bind_card` set `sign_status` = #{signStatus,jdbcType=VARCHAR}",
            "where `card_id` = #{cardId,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR}"
    })
    void updateSignStatusByCardIdAndChannel(@Param("signStatus")String signStatus, @Param("cardId")String cardId, @Param("channel")String channel);

    /**
     * 根据渠道和银行卡号查询
     *
     * @param channel    渠道
     * @param bankCardNo 银行卡
     * @param cuid       渠道用户id
     * @param assetBank  绑卡资方
     * @return BindCard
     */
    @Select({
            "<script>\n" +
                    "\tselect *\n" +
                    "    from bus_bind_card\n" +
                    "    where  channel = #{channel,jdbcType=VARCHAR} and bank_card_no = #{bankCardNo,jdbcType=VARCHAR}\n" +
                    "    <if test=\"cuid != null\" >\n" +
                    "      and cuid = #{cuid,jdbcType=VARCHAR} \n" +
                    "    </if>\n" +
                    "    <if test=\"assetBank != null\" >\n" +
                    "      and asset_bank = #{assetBank,jdbcType=VARCHAR} \n" +
                    "    </if>\n" +
                    "    order by id desc limit 1\n" +
                    "</script>"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.BindCardMapper.BaseResultMap")
    BindCard findByChannelAndCardNoAndCuidAndAssetBank(@Param("channel") String channel,
                                                       @Param("bankCardNo") String bankCardNo,
                                                       @Param("cuid") String cuid,
                                                       @Param("assetBank") String assetBank);

    /**
     * 根据渠道和流水号查询
     *
     * @param channel 渠道
     * @param serial  绑卡流水号
     * @return BindCard
     */
    @Select({
            "<script>" +
                    "select * " +
                    "from bus_bind_card " +
                    "where  channel = #{channel,jdbcType=VARCHAR} " +
                    "and serial = #{serial,jdbcType=VARCHAR} " +
                    " order by id desc limit 1 " +
                    "</script>",
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.BindCardMapper.BaseResultMap")
    BindCard findByChannelAndSerial(@Param("channel") String channel, @Param("serial") String serial);

    @Select({
            "<script>",
            "select * from `bus_bind_card`",
            "where `cuid` = #{cuid,jdbcType=VARCHAR}",
            "and `channel` = #{channel,jdbcType=VARCHAR}",
            "<if test=\"bankCardNos != null and bankCardNos.size() > 0\">",
            "  and `bank_card_no` in ",
            "  <foreach collection=\"bankCardNos\" item=\"item\" separator=\",\" open=\"(\" close=\")\">#{item,jdbcType=VARCHAR}</foreach>",
            "</if>",
            "</script>"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.BindCardMapper.BaseResultMap")
    List<BindCard> queryListByCuidAndChannelAndCardNos(@Param("cuid") String cuid, @Param("channel") String channel, @Param("bankCardNos") List<String> bankCardNos);


    @Select({
            " select * from bus_bind_card " +
                    "where channel = #{channel} " +
                    "and cuid = #{cuid} " +
                    "and bank_card_no = #{bankCardNo} " +
                    "and trans_serial = #{transSerial} " +
                    "order by updated_at desc limit 1 "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.BindCardMapper.BaseResultMap")
    BindCard findOneByChanAndCidAndBankNoAndTransSerial(@Param("channel") String channel,
                                                        @Param("cuid") String cuid,
                                                        @Param("bankCardNo") String bankCardNo,
                                                        @Param("transSerial") String transSerial);

    @Select({
            " select * from bus_bind_card " +
                    "where channel = #{channel} " +
                    "and cuid = #{cuid} " +
                    "and lend_scene = #{lendScene}"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.BindCardMapper.BaseResultMap")
    List<BindCard> findListByChanAndCidAndLendScene(@Param("channel") String channel,
                                                        @Param("cuid") String cuid,
                                                        @Param("lendScene") String lendScene);

    @Select({
            "select * from bus_bind_card where channel = #{channel,jdbcType=VARCHAR} and id_no = #{idNo,jdbcType=VARCHAR} order by id desc limit 1"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.BindCardMapper.BaseResultMap")
    BindCard findOneByChannelAndIdNo(@Param("channel") String channel, @Param("idNo") String idNo);
}