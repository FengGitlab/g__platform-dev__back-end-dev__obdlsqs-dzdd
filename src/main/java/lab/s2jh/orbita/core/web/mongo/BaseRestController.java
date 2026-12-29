package lab.s2jh.orbita.core.web.mongo;

import java.util.Arrays;

import javax.servlet.ServletRequest;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.web.bind.annotation.ModelAttribute;

import lab.s2jh.core.context.SpringContextHolder;
import lab.s2jh.core.util.EmptyUtil;
import lab.s2jh.support.service.DynamicConfigService;

public abstract class BaseRestController {
	public static final String KEY_CROSSDOMAIN_URLS = "crossdomain_urls";

	/**
	 * 跨域
	 * 
	 * @param req
	 * @param response
	 */
	@ModelAttribute
	public void crossDomain(ServletRequest req, HttpServletResponse response) {
		String originHeader = ((HttpServletRequest) req).getHeader("Origin");
		if (EmptyUtil.isEmpty(originHeader)) {
			return;
		}
		DynamicConfigService configService = SpringContextHolder.getBean(DynamicConfigService.class);
		String crossDomainUrls = configService.getString(KEY_CROSSDOMAIN_URLS);
		if (EmptyUtil.isEmpty(crossDomainUrls)) {
			return;
		}
		Arrays.asList(crossDomainUrls.split(","))
			.parallelStream()
			.map(String::trim)
			.forEach(url -> {
				if (originHeader.indexOf(url) > -1) {
					response.setHeader("Access-Control-Allow-Origin", originHeader);
					response.setHeader("Access-Control-Allow-Headers", "Range");
					response.setHeader("Access-Control-Allow-Credentials", "true");
					return;
				}
			});
	}
}
