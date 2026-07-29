package cn.caijiajia.fundcore.datapurge;

import cn.caijiajia.datapurge.route.IPurgeDbThreadLocalRouteKey;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import org.springframework.stereotype.Component;

/**
 * @author chenlong
 * @date 2019-10-17 15:46
 */
@Component
public class PurgeDbThreadLocalRouteKey implements IPurgeDbThreadLocalRouteKey {

    @Override
    public void setDbThreadLocalRouteKey(String dbKey) {
        DbKeyThreadlocalStore.setBankThreadLocal(dbKey);
    }

    @Override
    public void clearDbThreadLocalRouteKey() {
        DbKeyThreadlocalStore.clearBankThreadLocal();
    }

    @Override
    public String getDbThreadLocalRouteKey() {
        return DbKeyThreadlocalStore.getBankThreadLocal();
    }
}
