package cn.sunline.batch.controller.req;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 归档订单捞回请求
 *
 * @author changliang
 * @date 2026/4/1
 */
public class LoanArchRollbackReq {

    /**
     * 用户id（预留分库分表路由）
     */
    @NotBlank(message = "用户uid不能为空")
    private String uid;

    /**
     * 订单号列表
     */
    @NotEmpty(message = "订单号列表不能为空")
    @Size(max = 10, message = "单次捞回订单数量不能超过10个")
    private List<String> billNos;

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public List<String> getBillNos() {
        return billNos;
    }

    public void setBillNos(List<String> billNos) {
        this.billNos = billNos;
    }
}
