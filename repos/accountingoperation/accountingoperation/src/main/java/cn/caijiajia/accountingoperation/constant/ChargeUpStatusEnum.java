package cn.caijiajia.accountingoperation.constant;

import java.util.Arrays;
import java.util.List;

/**
 * Date:2018/11/20
 * Time:下午6:00
 *
 * @author:lilongsheng
 */
public enum ChargeUpStatusEnum {
    /*
     * 准备中
     * 上传EXECL文件后的状态，无校验
     * */
    PREPARING,
    /*
     * 挂账成功
     * 挂账成功的状态
     * */
    CHARGE_UP_SUCCESS,
    /*
     * 挂账失败
     * 校验后（格式校验，银行流水号校验失败）的状态
     * */
    CHARGRE_UP_FAIL,
    /*
     * 挂账中
     * 溢缴款金额不为0时的状态
     * */
    CHARGING_UP,
    /*
     * 删除
     * 挂账记录删除
     * */
    CHARGE_UP_DELETED,
    /*
     * 取消
     * 取消一批挂账记录
     * */
    CHARGE_UP_CANCELED,
    /*
     * 修改中（置灰）
     * 正在修改一个挂账记录
     * */
    CHARGE_UP_EDITING,

    /*
     * 挂账记录正在被处理（置灰）
     * 正在修改一个挂账记录
     * */
    CHARGE_UP_DOING,

    /**
     * 销账处理中
     */
    CHARGE_OFF_DOING,


    /**
     * 退款处理中
     */
    REFUND_DOING,;

    /**
     * 获取初始化和锁定的状态
     * @return
     */
    public static List<String> getStatus(){
        return Arrays.asList(CHARGING_UP.name(), CHARGE_UP_DOING.name());
    }

    /**
     * 校验是否初始化状态
     * @param status
     * @return
     */
    public static boolean checkInit(String status){
        return ChargeUpStatusEnum.CHARGING_UP.name().equals(status);
    }

    /**
     * 校验是否锁定状态
     * @param status
     * @return
     */
    public static boolean checkLock(String status){
        return ChargeUpStatusEnum.CHARGE_UP_DOING.name().equals(status);
    }

    /**
     * 获取初始化和锁定的状态
     * CHARGE_UP_DOING:线下还款预约/线下还款工单
     * REFUND_DONNG:挂账退款
     * CHARGE_OFF_DOING:人工销账
     * @return
     */
    public static List<String> getProcessingStatus(){
        return Arrays.asList(CHARGE_UP_DOING.name(), REFUND_DOING.name(),  CHARGE_OFF_DOING.name(), CHARGE_UP_EDITING.name());
    }

}
