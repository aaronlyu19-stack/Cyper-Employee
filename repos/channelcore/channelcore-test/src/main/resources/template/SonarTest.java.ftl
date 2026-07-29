package ${clsPkg};

import cn.caijiajia.channelcore.test.PowerMockBaseTest;

import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.powermock.api.mockito.PowerMockito.*;
import static org.mockito.Matchers.*;
import java.util.ArrayList;
import java.util.HashMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

<#list importPkg as pkg>
    <#if pkg!='String' && pkg != 'void' && pkg != 'int' && pkg != 'boolean' && pkg != 'Integer' >
import ${pkg};
    </#if>
</#list>

/**
* <p>
* </p>
*
* @author ${author}
* @since ${date}
*/
public class ${mockClassName}Test extends PowerMockBaseTest {
@InjectMocks
private ${injectMock.propertyType} ${injectMock.propertyName};

<#list mockFieldList as field>
    @Mock
    private ${field.propertyType} ${field.propertyName};
</#list>
<#list mockMethodList as method>
    @Test
    public void ${method.methodName}() throws Exception {
    <#list mockCallMethodList as m>
        <#if m.returnResult=="">doAnswer( invocation -> {return null; }).</#if>when(${m.propertyName}, "${m.methodName}" ${m.params})<#if m.returnResult!="">.thenReturn(${m.returnResult})</#if>;
    </#list>
    ${injectMock.propertyName}.${method.methodName}(${method.callParams});
    }
</#list>
}

