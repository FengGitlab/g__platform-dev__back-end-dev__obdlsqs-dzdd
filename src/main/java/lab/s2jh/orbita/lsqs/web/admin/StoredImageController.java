package lab.s2jh.orbita.lsqs.web.admin;

import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.annotation.JsonView;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lab.s2jh.core.annotation.MenuData;
import lab.s2jh.core.annotation.MetaData;
import lab.s2jh.core.util.PageModel;
import lab.s2jh.core.web.json.JsonViews;
import lab.s2jh.core.web.view.OperationResult;
import lab.s2jh.orbita.core.service.mongo.MongoBaseService;
import lab.s2jh.orbita.core.web.mongo.MongoBaseController;
import lab.s2jh.orbita.lsqs.entity.GeoLayer;
import lab.s2jh.orbita.lsqs.entity.LayerCategory;
import lab.s2jh.orbita.lsqs.entity.StoredImage;
import lab.s2jh.orbita.lsqs.service.LayerCategoryService;
import lab.s2jh.orbita.lsqs.service.StoredImageService;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@MetaData("影像存储管理")
@Controller
@RequestMapping(value = "/admin/lsqs/stored-image")
public class StoredImageController extends MongoBaseController<StoredImage, String> {

    @Autowired
    private StoredImageService storedImageService;

    @Autowired
    private LayerCategoryService layerCategoryService;

    @Override
    protected MongoBaseService<StoredImage, String> getEntityService() {
        return storedImageService;
    }

    @ModelAttribute
    public void prepareModel(
            HttpServletRequest request,
            Model model,
            @RequestParam(value = "id", required = false) String id) {
        super.initPrepareModel(model, request);
    }

    @MenuData("绿水青山:影像存储")
    @RequiresPermissions("绿水青山:影像存储")
    @RequestMapping(value = "", method = RequestMethod.GET)
    public String index(Model model) {
        return "admin/lsqs/storedImage-index";
    }

    @RequiresPermissions("绿水青山:影像存储")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    @ResponseBody
    @JsonView(JsonViews.Admin.class)
    public PageModel<StoredImage> findByPage(HttpServletRequest request) {
        PageModel<StoredImage> pageModel = super.findByPage(StoredImage.class, request);
        pageModel.getContent().forEach(image -> {
            if (StringUtils.isNotBlank(image.getLayerCategoryId())) {
                LayerCategory layerCategory = layerCategoryService.findOne(image.getLayerCategoryId());
                if (layerCategory != null) {
                    image.setLayerCategory(layerCategory.getThematicType() + ":" + layerCategory.getProject());
                } else {
                    image.setLayerCategoryId(null);
                    storedImageService.save(image);
                }
            }
        });
        return pageModel;
    }

    @RequiresPermissions("绿水青山:影像存储")
    @RequestMapping(value = "/edit", method = RequestMethod.GET)
    public String editShow(@ModelAttribute("entity") StoredImage entity, Model model) {
        List<LayerCategory> enabledLayerCategories = layerCategoryService.findBy("disabled", false);
        Map<String, List<LayerCategory>> layerCategoryMap = Maps.newHashMap();
        enabledLayerCategories.forEach(layerCategory -> {
            List<LayerCategory> layerCategories = layerCategoryMap.get(layerCategory.getThematicType());
            if (layerCategories == null) {
                layerCategories = Lists.newArrayList();
            }
            layerCategories.add(layerCategory);
            layerCategoryMap.put(layerCategory.getThematicType(), layerCategories);
        });
        model.addAttribute("layerCategories", layerCategoryMap);

        LayerCategory currLayerCategory = layerCategoryService.findOne(entity.getLayerCategoryId());
        if (currLayerCategory != null) {
            model.addAttribute("layerCategoryProject", currLayerCategory.getProject());
        } else {
            model.addAttribute("layerCategoryProject", "请选择图层分类");
        }

        model.addAttribute("fileTypes", GeoLayer.FileTypeEnum.values());

        return "admin/lsqs/storedImage-inputBasic";
    }

    @RequiresPermissions("绿水青山:影像存储")
    @RequestMapping(value = "/edit", method = RequestMethod.POST)
    @ResponseBody
    public OperationResult editSave(@ModelAttribute("entity") StoredImage entity, @RequestParam(required = false) String dbfHeaderMappings) {
        List<Map<String, String>> mappings = (List<Map<String, String>>) JSONObject.parse(dbfHeaderMappings);
        entity.getLayer().setDbfHeaderMappings(mappings);
        return super.editSave(entity);
    }

    @RequiresPermissions("绿水青山:影像存储")
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    @ResponseBody
    public OperationResult delete(@RequestParam("ids") String... ids) {
        return super.delete(ids);
    }

}