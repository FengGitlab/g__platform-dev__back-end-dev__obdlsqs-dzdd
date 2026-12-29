package lab.s2jh.orbita.lsqs.web.rest;

import com.fasterxml.jackson.annotation.JsonView;
import com.google.common.collect.Maps;
import lab.s2jh.core.security.PlatformTokenFilter;
import lab.s2jh.core.util.EmptyUtil;
import lab.s2jh.core.web.json.JsonViews;
import lab.s2jh.core.web.view.OperationResult;
import lab.s2jh.orbita.lsqs.entity.StoredImage;
import lab.s2jh.orbita.lsqs.service.LayerCategoryService;
import lab.s2jh.orbita.lsqs.service.StoredImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 专题图接口
 * 
 * @author chenh
 */
@RestController
@RequestMapping("stored-image")
public class ImageRestController {

	@Autowired
	private LayerCategoryService layerCategoryService;

	@Autowired
	private StoredImageService storedImageService;
	
	
	/**
	 * 
	 */
	@JsonView({JsonViews.Public.class})
	@GetMapping("validate")
	public OperationResult validate(HttpServletRequest httpServletRequest) {
		Object c=httpServletRequest.getAttribute(PlatformTokenFilter.SHIRO_ERR_CODE);
		if(c!=null){
			return OperationResult.buildFailureResult("请先登录");
		}
		return OperationResult.buildSuccessResult("登陆成功");
	}

	/**
	 * 可选项获取
	 */
	@JsonView({JsonViews.Public.class})
	@GetMapping("option")
	public OperationResult option(HttpServletRequest httpServletRequest) {
		Object c=httpServletRequest.getAttribute(PlatformTokenFilter.SHIRO_ERR_CODE);
		if(c!=null){
			return OperationResult.buildFailureResult("请先登录");
		}
		Map<String, Object> optionMap = Maps.newHashMap();

		List<Map<String, Object>> layerCategoryOptions = layerCategoryService.getEnabledAllCategoryOption();
		optionMap.put("layerCategory", layerCategoryOptions);

		List<String> positionList = storedImageService.positionOption();
		optionMap.put("position", positionList);

		return OperationResult.buildSuccessResult(optionMap);
	}

	/**
	 * 图层分类获取
	 * 
	 * @param position
	 *            地理位置
	 */
	@JsonView({JsonViews.Public.class})
	@GetMapping("category")
	public OperationResult category(@RequestParam("position") String position,
			HttpServletRequest httpServletRequest) {
		Object c=httpServletRequest.getAttribute(PlatformTokenFilter.SHIRO_ERR_CODE);
		if(c!=null){
			return OperationResult.buildFailureResult("请先登录");
		}
		List<String> categoryIds = storedImageService.getCategoryIdsByPosition(position);
		List<Map<String, Object>> categories = layerCategoryService.getAllCategoryOptionByIds(categoryIds);

		return OperationResult.buildSuccessResult(OperationResult.buildSuccessResult(categories));
	}

	/**
	 * 图层获取
	 * 
	 * @param categoryId
	 *            图层分类ID
	 * @param position
	 *            地理位置
	 */
	@JsonView({JsonViews.Public.class})
	@GetMapping("by-category")
	public OperationResult findImage(
	    @RequestParam("categoryId") String categoryId,
	    @RequestParam("position") String position,
	    HttpServletRequest httpServletRequest) {
		Object c=httpServletRequest.getAttribute(PlatformTokenFilter.SHIRO_ERR_CODE);
		if(c!=null){
			return OperationResult.buildFailureResult("请先登录");
		}
		if (EmptyUtil.isEmpty(categoryId)) {
			return OperationResult.buildFailureResult("缺少参数");
		}
		List<StoredImage> storedImages = storedImageService
		    .findEnabledByProjectAndPosition(categoryId, position);
		return OperationResult.buildSuccessResult(storedImages);
	}

}
