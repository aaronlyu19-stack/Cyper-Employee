package cn.caijiajia.channelcore.difference.liantong.entity.webvo.filetransfer;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LiantongFileTransferResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 123212323232323L;
    private String pictureToken;
}
