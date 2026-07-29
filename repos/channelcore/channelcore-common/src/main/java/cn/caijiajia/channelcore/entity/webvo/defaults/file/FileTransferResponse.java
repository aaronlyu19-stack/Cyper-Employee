package cn.caijiajia.channelcore.entity.webvo.defaults.file;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileTransferResponse extends DefaultResponseBody {
    private static final long serialVersionUID = 2563238571315476889L;

    private List<ImageInfoReq> fileList;
}
