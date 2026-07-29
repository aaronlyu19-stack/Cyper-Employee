package cn.caijiajia.accountingoperation.common.bo;

import cn.caijiajia.accountingoperation.common.constants.CommonGrayEnum;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/4/1 15:46
 */
@Data
public class CommonGraySwitchConfigBo {
        /**
         * AO灰度
         */
        private CommonGrayEnum commonGrayFlag = CommonGrayEnum.FALSE;

        /**
         * CommonGrayEnum.GRAY 时生效
         */
        private List<String> grayUidPrefixList = new ArrayList<>();

}
