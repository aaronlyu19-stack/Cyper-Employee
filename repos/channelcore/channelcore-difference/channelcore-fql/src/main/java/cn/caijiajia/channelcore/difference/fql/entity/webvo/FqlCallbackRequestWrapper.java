package cn.caijiajia.channelcore.difference.fql.entity.webvo;

import cn.caijiajia.channelcore.facade.Request;
import lombok.*;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;


/**
 * 360数科智信公共请求参数
 *
 * @author wangtaotao
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FqlCallbackRequestWrapper implements Request, Serializable {

   private static final long serialVersionUID = -3930174662952475499L;
   private FqlRequestWrapper data;


}
