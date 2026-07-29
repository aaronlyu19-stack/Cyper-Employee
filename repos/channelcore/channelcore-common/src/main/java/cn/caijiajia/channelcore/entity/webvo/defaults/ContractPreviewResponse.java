package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContractPreviewResponse extends DefaultResponseBody {


    private static final long serialVersionUID = -4708467521473559300L;

    /** 合同标题 */
    private String title;

    /** 合同内容 */
    private String contractContent;

}
