package cn.caijiajia.hbloandeal.filter;

import cn.caijiajia.hbloandeal.service.memoization.Memoizationable;
import org.springframework.context.ApplicationContext;
import org.springframework.core.annotation.Order;
import org.springframework.web.context.support.WebApplicationContextUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collection;
import java.util.Map;

/**
 * Created by Terry on 2019/1/15.
 */

@WebFilter(urlPatterns = "/*", filterName = "memoization")
@Order(10)
public class MemoizationCacheFilter extends OncePerRequestFilter {

    private Collection<Memoizationable> memoizationServices;

    @Override
    protected void doFilterInternal(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, FilterChain filterChain) throws ServletException, IOException {
        if (memoizationServices == null) {
            ApplicationContext applicationContext = WebApplicationContextUtils.getWebApplicationContext(getServletContext());
            Map<String, Memoizationable> beans = applicationContext.getBeansOfType(Memoizationable.class);
            memoizationServices = beans.values();
        }

        if (memoizationServices != null && memoizationServices.size() > 0) {
            for (Memoizationable memoization : memoizationServices) {
                memoization.initialize();
            }
        }

        filterChain.doFilter(httpServletRequest, httpServletResponse);

        if (memoizationServices != null && memoizationServices.size() > 0) {
            for (Memoizationable memoization : memoizationServices) {
                memoization.clear();
            }
        }
    }
}
