package cn.caijiajia.payment.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.http.HttpResponse;

/**
 * Created by huchaofeng on 2017/6/20.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HttpLogBo {
    private String uri;
    private HttpResponse response;
    private String requestString;
    private String requestMethod;
    private long requestTime;
    private long interval;
    private String exceptionMessage;
    private int connectionTimeout;
    private int socketTimeout;
}
