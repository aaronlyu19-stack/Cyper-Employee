package cn.caijiajia.customercenter.migration.bo.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.customercenter.migration.card.po.OriginalCardBin;
import cn.caijiajia.customercenter.migration.card.po.User;

import java.util.Date;

/**
 * 原有card系统查询card返回对象
 *
 * @author 黄昊
 * @date 2024/8/30 2:12 PM
 */
public class CardBo {


    public static final Integer BIND = 1;
    public static final Integer UNBIND = 0;

    private Integer id;
    private String cardId;
    private CardType cardType;
    private String cardNo;
    private User user;
    private String mobile;
    private Integer bindStatus = BIND;
    private Long functions;
    private OriginalCardBin cardBin;
    private Integer creditcardLimit;
    private String creditcardDueDate;
    private String cardPic;
    private String fromAppName;
    private String fundttCardId;
    private Date createdAt;
    private Date updatedAt;

    public CardBo() {

    }

    public CardBo(String cardId, CardType cardType, String cardNo, User user, String mobile, Long functions, OriginalCardBin cardBin,
                Integer creditcardLimit, String creditcardDueDate, String cardPic, String fromAppName, String fundttCardId) {
        this.cardId = cardId;
        this.cardType = cardType;
        this.cardNo = cardNo;
        this.user = user;
        this.mobile = mobile;
        this.functions = functions;
        this.cardBin = cardBin;
        this.creditcardLimit = creditcardLimit;
        this.creditcardDueDate = creditcardDueDate;
        this.cardPic = cardPic;
        this.fromAppName = fromAppName;
        this.fundttCardId = fundttCardId;
    }

    /**
     * @return the bindStatus
     */
    public Integer getBindStatus() {
        return bindStatus;
    }

    /**
     * @param bindStatus the bindStatus to set
     */
    public void setBindStatus(Integer bindStatus) {
        this.bindStatus = bindStatus;
    }

    /**
     * @return the id
     */
    public Integer getId() {
        return id;
    }

    /**
     * @param id the id to set
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * @return the cardId
     */
    public String getCardId() {
        return cardId;
    }

    /**
     * @param cardId the cardId to set
     */
    public void setCardId(String cardId) {
        this.cardId = cardId;
    }

    /**
     * @return the cardType
     */
    public CardType getCardType() {
        return cardType;
    }

    /**
     * @param cardType the cardType to set
     */
    public void setCardType(CardType cardType) {
        this.cardType = cardType;
    }

    /**
     * @return the cardNo
     */
    public String getCardNo() {
        return cardNo;
    }

    /**
     * @param cardNo the cardNo to set
     */
    public void setCardNo(String cardNo) {
        this.cardNo = cardNo;
    }

    /**
     * @return the user
     */
    public User getUser() {
        return user;
    }

    /**
     * @param user the user to set
     */
    public void setUser(User user) {
        this.user = user;
    }

    /**
     * @return the mobile
     */
    public String getMobile() {
        return mobile;
    }

    /**
     * @param mobile the mobile to set
     */
    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    /**
     * @return the functions
     */
    public Long getFunctions() {
        return functions;
    }

    /**
     * @param functions the functions to set
     */
    public void setFunctions(Long functions) {
        this.functions = functions;
    }

    /**
     * @return the cardBin
     */
    public OriginalCardBin getCardBin() {
        return cardBin;
    }

    /**
     * @param cardBin the cardBin to set
     */
    public void setCardBin(OriginalCardBin cardBin) {
        this.cardBin = cardBin;
    }

    /**
     * @return the creditcardLimit
     */
    public Integer getCreditcardLimit() {
        return creditcardLimit;
    }

    /**
     * @param creditcardLimit the creditcardLimit to set
     */
    public void setCreditcardLimit(Integer creditcardLimit) {
        this.creditcardLimit = creditcardLimit;
    }

    /**
     * @return the creditcardDueDate
     */
    public String getCreditcardDueDate() {
        return creditcardDueDate;
    }

    /**
     * @param creditcardDueDate the creditcardDueDate to set
     */
    public void setCreditcardDueDate(String creditcardDueDate) {
        this.creditcardDueDate = creditcardDueDate;
    }

    /**
     * @return the cardPic
     */
    public String getCardPic() {
        return cardPic;
    }

    /**
     * @param cardPic the cardPic to set
     */
    public void setCardPic(String cardPic) {
        this.cardPic = cardPic;
    }

    /**
     * @return the fromAppName
     */
    public String getFromAppName() {
        return fromAppName;
    }

    /**
     * @param fromAppName the fromAppName to set
     */
    public void setFromAppName(String fromAppName) {
        this.fromAppName = fromAppName;
    }

    /**
     * @return the fundttCardId
     */
    public String getFundttCardId() {
        return fundttCardId;
    }

    /**
     * @param fundttCardId the fundttCardId to set
     */
    public void setFundttCardId(String fundttCardId) {
        this.fundttCardId = fundttCardId;
    }

    /**
     * @return the createdAt
     */
    public Date getCreatedAt() {
        return createdAt;
    }

    /**
     * @param createdAt the createdAt to set
     */
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * @return the updatedAt
     */
    public Date getUpdatedAt() {
        return updatedAt;
    }

    /**
     * @param updatedAt the updatedAt to set
     */
    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

}
