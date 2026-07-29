import cn.caijiajia.framework.exceptions.CjjClientException
import cn.caijiajia.fundcore.bo.common.LprQueryResult
import cn.caijiajia.fundcore.constant.ErrorResponse
import cn.caijiajia.fundcore.enums.StatusEnum
import cn.caijiajia.fundcore.enums.TransCodeEnum
import cn.caijiajia.fundcore.service.CommonService
import cn.caijiajia.fundcore.service.fundcore.lpr.impl.sdictktrust.SdictktrustLprInfoResolveService
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor
import cn.caijiajia.loanutil.enums.BankEnum
import cn.caijiajia.redis.client.RedisClient
import cn.caijiajia.redis.client.impl.DefaultStringRedisTemplate
import com.alibaba.fastjson.JSON
import org.springframework.data.redis.core.RedisOperations
import spock.lang.Specification

class SdictktrustLprInfoResolveServiceTest extends Specification {

    private SdictktrustLprInfoResolveService sdictktrustLprInfoResolveService = new SdictktrustLprInfoResolveService()

    private void initMock() {
        sdictktrustLprInfoResolveService.commonService = Mock(CommonService)
        sdictktrustLprInfoResolveService.fundGatewayAdaptor = Mock(FundGatewayAdaptor)
        sdictktrustLprInfoResolveService.redisClient = Mock(RedisClient)

    }

    private String getBankName() {
        return BankEnum.SDICTKTRUST.name()
    }

    def "正常保存国投LPR信息"() {
        given:
            initMock()
            sdictktrustLprInfoResolveService.commonService.isDarkness(getBankName()) >> false
            LprQueryResult lprQueryResult = new LprQueryResult()
            lprQueryResult.with {
                publishDate = "2020-07-01"
                baseRate = "0.02"
                status = StatusEnum.SUCCESS
            }
            1*sdictktrustLprInfoResolveService.fundGatewayAdaptor.sendMsg(getBankName(), TransCodeEnum.QUERY_LPR, _ , LprQueryResult.class) >> lprQueryResult

        when:
            RedisOperations redisOperations = new DefaultStringRedisTemplate()
            1*sdictktrustLprInfoResolveService.redisClient.getRedisOps() >> redisOperations
            sdictktrustLprInfoResolveService.saveLprInfo()
        then: "验证结果,redis异常排除"
            thrown(IllegalArgumentException)
    }


    def "异常保存国投LPR信息"() {
        given:
            initMock()
            sdictktrustLprInfoResolveService.commonService.isDarkness(getBankName()) >> false
            LprQueryResult lprQueryResult = new LprQueryResult()
            lprQueryResult.with {
                publishDate = "2020-07-01"
                baseRate = "0.02"
            }
            1*sdictktrustLprInfoResolveService.fundGatewayAdaptor.sendMsg(getBankName(), TransCodeEnum.QUERY_LPR, _ , LprQueryResult.class) >> lprQueryResult

        when:
            RedisOperations redisOperations = new DefaultStringRedisTemplate()
            0*sdictktrustLprInfoResolveService.redisClient.getRedisOps() >> redisOperations
            sdictktrustLprInfoResolveService.saveLprInfo()
            sdictktrustLprInfoResolveService.saveLprInfo()
        then: "验证结果"
            def e = thrown(CjjClientException)
            e.getMessage() == ErrorResponse.LPR_QUERY_ERROR_MSG
    }

    def "获取国投LPR信息" () {
        given:
            initMock()
            LprQueryResult lprQueryResult = new LprQueryResult()
            lprQueryResult.with {
                publishDate = "2020-07-01"
                baseRate = "0.02"
            }
            sdictktrustLprInfoResolveService.redisClient.get(String.join(":", "fundcore", "lprInfo", getBankName())) >> JSON.toJSONString(lprQueryResult)
        when:
            LprQueryResult result = sdictktrustLprInfoResolveService.getLprInfo()
        then:
            result == lprQueryResult
    }

}