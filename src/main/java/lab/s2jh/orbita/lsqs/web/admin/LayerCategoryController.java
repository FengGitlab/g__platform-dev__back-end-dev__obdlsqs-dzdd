package lab.s2jh.orbita.lsqs.web.admin;

import javax.servlet.http.HttpServletRequest;

import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.fasterxml.jackson.annotation.JsonView;

import lab.s2jh.core.annotation.MenuData;
import lab.s2jh.core.annotation.MetaData;
import lab.s2jh.core.util.PageModel;
import lab.s2jh.core.web.json.JsonViews;
import lab.s2jh.core.web.view.OperationResult;
import lab.s2jh.orbita.core.service.mongo.MongoBaseService;
import lab.s2jh.orbita.core.web.mongo.MongoBaseController;
import lab.s2jh.orbita.lsqs.entity.LayerCategory;
import lab.s2jh.orbita.lsqs.service.LayerCategoryService;

@MetaData("图层分类管理")
@Controller
@RequestMapping(value = "/admin/lsqs/layer-category")
public class LayerCategoryController extends MongoBaseController<LayerCategory, String> {

	@Autowired
	private LayerCategoryService layerCategoryService;

	@Override
	protected MongoBaseService<LayerCategory, String> getEntityService() {
		return layerCategoryService;
	}

	@ModelAttribute
	public void prepareModel(
	    HttpServletRequest request,
	    Model model,
	    @RequestParam(value = "id", required = false) String id) {
		super.initPrepareModel(model, request);
	}

	@MenuData("绿水青山:图层分类")
	@RequiresPermissions("绿水青山:图层分类")
	@RequestMapping(value = "", method = RequestMethod.GET)
	public String index(Model model) {
		return "admin/lsqs/layerCategory-index";
	}

	@RequiresPermissions("绿水青山:图层分类")
	@RequestMapping(value = "/list", method = RequestMethod.GET)
	@ResponseBody
	@JsonView(JsonViews.Admin.class)
	public PageModel<LayerCategory> findByPage(HttpServletRequest request) {
		return super.findByPage(LayerCategory.class, request);
	}

	@RequiresPermissions("绿水青山:图层分类")
	@RequestMapping(value = "/edit", method = RequestMethod.GET)
	public String editShow(Model model) {
		return "admin/lsqs/layerCategory-inputBasic";
	}

	@RequiresPermissions("绿水青山:图层分类")
	@RequestMapping(value = "/edit", method = RequestMethod.POST)
	@ResponseBody
	public OperationResult editSave(@ModelAttribute("entity") LayerCategory entity, Model model) {
		return super.editSave(entity);
	}

	@RequiresPermissions("绿水青山:图层分类")
	@RequestMapping(value = "/delete", method = RequestMethod.POST)
	@ResponseBody
	public OperationResult delete(@RequestParam("ids") String... ids) {
		return super.delete(ids);
	}
}