package cn.caijiajia.fundcore.bo.ycbo.response;

import com.alibaba.fastjson.JSONObject;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @Description: 信托计划响应
 * @Author: zhanghua
 * @CreateDate: 2019/4/15 2:01 PM
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019/4/15 2:01 PM
 * @UpdateRemark:
 * @Version: 1.0
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
public class TrustPlanResponse
        extends BaseResponse<TrustPlanResponse.TrustPlanResBo> {

    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }

    /**
     * 信托计划
     */
    @Getter
    @Setter
    public static class TrustPlanResBo {
        /**
         * 信托计划数组
         */
        private List<Approve> approvearray;

        @Override
        public String toString() {
            return JSONObject.toJSONString(this);
        }

    }

    /**
     * 信托计划数组
     */
    @Getter
    @Setter
    public static class Approve {

        /**
         * 信托计划编号
         */
        private String trustPlanNo;

        /**
         * 信托产品编号
         */
        private String trustProdCode;

        /**
         * 信托产品名称
         */
        private String trustProdName;

        /**
         * 期数
         */
        private String period;

        /**
         * 开始日期
         */
        private String startDate;

        /**
         * 到期日期
         */
        private String endDate;

        /**
         * 产品额度
         */
        private String limit;

        /**
         * 剩余额度
         */
        private String restLimit;

        @Override
        public String toString() {
            return JSONObject.toJSONString(this);
        }

    }
}
