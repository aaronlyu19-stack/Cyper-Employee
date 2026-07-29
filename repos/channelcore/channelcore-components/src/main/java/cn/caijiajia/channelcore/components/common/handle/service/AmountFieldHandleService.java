package cn.caijiajia.channelcore.components.common.handle.service;

import cn.caijiajia.channelcore.components.common.handle.item.AmountFieldHandleVo;
import cn.caijiajia.channelcore.constants.channelfront.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.utils.NumberUtil;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 金额字段处理
 *
 * @author wuxiaoxing
 * @date 2023/4/26 17:08
 */
@Service
public class AmountFieldHandleService implements IFieldHandleService {

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.AMOUNT.name();
    }

    /**
     * 字符串元转分
     *
     * @param amountFieldHandleVo amountFieldHandleVo
     * @return fen
     */
    public Integer yuan2Fen(AmountFieldHandleVo amountFieldHandleVo) {
        return NumberUtil.yuan2Fen(amountFieldHandleVo.getAmount());
    }

    /**
     * double元转分
     *
     * @param amountFieldHandleVo amountFieldHandleVo
     * @return fen
     */
    public Integer doubleYuan2Fen(AmountFieldHandleVo amountFieldHandleVo) {
        return NumberUtil.yuan2Fen(amountFieldHandleVo.getDoubleAmount());
    }

    /**
     * decimal元转分
     *
     * @param amountFieldHandleVo amountFieldHandleVo
     * @return fen
     */
    public Integer decimalYuan2Fen(AmountFieldHandleVo amountFieldHandleVo) {
        final BigDecimal decimalAmount = amountFieldHandleVo.getDecimalAmount();
        if (decimalAmount != null) {
            return decimalAmount.multiply(new BigDecimal(100)).setScale(2, RoundingMode.DOWN).intValue();
        }
        return null;
    }

    /**
     * 分转double元
     *
     * @param amountFieldHandleVo amountFieldHandleVo
     * @return fen
     */
    public Double fen2DoubleYuan(AmountFieldHandleVo amountFieldHandleVo) {
        return NumberUtil.fen2YuanDouble(amountFieldHandleVo.getIntegerAmount());
    }

    /**
     * 将分转换为元的BigDecimal对象。
     * <p>
     * 此方法接收一个AmountFieldHandleVo对象，该对象包含以分表示的金额。
     * 它使用NumberUtil的fen2Yuan方法将分转换为元，并返回一个BigDecimal对象，
     * 以便进行更精确的货币计算。
     *
     * @param amountFieldHandleVo 包含待转换金额的Vo对象，金额以整数形式表示（分）。
     * @return BigDecimal 表示的元金额。
     */
    public BigDecimal fen2DecimalYuan(AmountFieldHandleVo amountFieldHandleVo) {
        return new BigDecimal(NumberUtil.fen2Yuan(amountFieldHandleVo.getIntegerAmount()));
    }

}
