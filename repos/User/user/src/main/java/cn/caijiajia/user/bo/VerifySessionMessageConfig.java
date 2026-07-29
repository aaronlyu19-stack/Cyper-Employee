package cn.caijiajia.user.bo;

import cn.caijiajia.mvc.constants.GlobalErrorResponseConstants;
import com.google.common.collect.Lists;
import lombok.Data;

import java.util.List;

/**
 * DiffDeviceSessionConfig
 *
 * @author huangchengkang
 * @date 2021/10/23 12:30
 */
@Data
public class VerifySessionMessageConfig {
    private boolean enabled = true;
    private List<String> diffDeviceExcludeCjjIds = Lists.newArrayList("","null","NULL","P_C_NOT_SET");
    private String diffDeviceSessionMessage = "您的账号于{date}在{deviceName}设备上登录";
    private String diffDeviceSessionDateFormat = "M月d日H时mm分";
    private String defaultDeviceName = "其他";
    private String defaultMessage = GlobalErrorResponseConstants.SESSION_TIMEOUT_ERROR_MESSAGE;
}
