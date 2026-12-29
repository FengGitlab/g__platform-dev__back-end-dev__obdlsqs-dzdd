package lab.s2jh.orbita.core.web.mongo;

import com.google.common.collect.Maps;
import lab.s2jh.core.exception.WebException;
import lab.s2jh.core.pagination.GroupPropertyFilter;
import lab.s2jh.core.pagination.PropertyFilter;
import lab.s2jh.core.util.DateUtils;
import lab.s2jh.core.util.PageModel;
import lab.s2jh.core.web.view.OperationResult;
import lab.s2jh.orbita.core.entity.mongo.MongoBaseEntity;
import lab.s2jh.orbita.core.service.mongo.MongoBaseService;
import org.springframework.beans.propertyeditors.CustomDateEditor;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;

import javax.servlet.http.HttpServletRequest;
import java.io.Serializable;
import java.lang.reflect.ParameterizedType;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

public abstract class MongoBaseController<T extends MongoBaseEntity, ID extends Serializable> extends BaseRestController {

    /**
     * 子类指定泛型对应的实体Service接口对象
     */
    abstract protected MongoBaseService<T, ID> getEntityService();

    /**
     * 实体泛型对应的Class定义
     */
    protected Class<T> entityClass;

    /**
     * 主键泛型对应的Class定义
     */
    protected Class<ID> entityIdClass;

    /**
     * 初始化构造方法，计算相关泛型对象
     */
    @SuppressWarnings("unchecked")
    public MongoBaseController() {
        super();
        // 通过反射取得Entity的Class.
        try {
            Object genericClz = getClass().getGenericSuperclass();
            if (genericClz instanceof ParameterizedType) {
                entityClass = (Class<T>) ((ParameterizedType) genericClz).getActualTypeArguments()[0];
                entityIdClass = (Class<ID>) ((ParameterizedType) genericClz).getActualTypeArguments()[1];
            }
        } catch (Exception e) {
            throw new WebException(e.getMessage(), e);
        }
    }

    protected T initPrepareModel(Model model, HttpServletRequest request) {
        T entity = null;
        entity = getEntityService().findOne(request.getParameter("id"));

        if (entity == null) {
            try {
                entity = entityClass.newInstance();// new class（）；
            } catch (InstantiationException e) {
                e.printStackTrace();
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        }
        model.addAttribute("clazz", entityClass.getName());
        model.addAttribute("entity", entity);

        return entity;
    }

    protected OperationResult editSave(T entity) {
        getEntityService().save(entity);
        Map<String, Object> result = Maps.newHashMap();
        // result.put("id", entity.getId());
        return OperationResult.buildSuccessResult("数据保存处理完成", result);
    }

    protected OperationResult delete(String... ids) {
        getEntityService().removeAll(ids);
        return OperationResult.buildSuccessResult("成功删除所选选取记录:" + ids.length + "条");
    }

    protected PageModel<T> findByPage(int pageNo, int pageSize, String[] params, Object[] values, String order) {

        return getEntityService().pageByProps(pageNo, pageSize, params, values, order);
    }

    protected PageModel<T> findByPage(HttpServletRequest request) {
        Pageable pageable = PropertyFilter.buildPageableFromHttpRequest(request);
        return getEntityService().pageByProps(pageable.getPageNumber(), pageable.getPageSize(), null, null, "id dese");

    }

    protected PageModel<T> findByPage(Class<T> clazz, HttpServletRequest request) {
        Pageable pageable = PropertyFilter.buildPageableFromHttpRequest(request);
        GroupPropertyFilter groupFilter = GroupPropertyFilter.buildFromHttpRequest(clazz, request);
        appendFilterProperty(groupFilter);
        return getEntityService()
                .findPage(pageable.getPageNumber(), pageable.getPageSize(), groupFilter,
                        new Sort(
                                new Sort.Order(Sort.Direction.fromString(request.getParameter("sord")),
                                        request.getParameter("sidx"))));
    }

    /**
     * 子类额外追加过滤限制条件的入口方法，一般基于当前登录用户强制追加过滤条件 注意：凡是基于当前登录用户进行的控制参数，一定不要通过页面请求参数方式传递，存在用户篡改请求数据访问非法数据的风险
     * 因此一定要在Controller层面通过覆写此回调函数或自己的业务方法中强制追加过滤条件
     *
     * @param filters 已基于Request组装好查询条件的集合对象
     */
    protected void appendFilterProperty(GroupPropertyFilter groupPropertyFilter) {

    }

    /**
     * 为了防止用户恶意传入数据修改不可访问的属性，采用白名单机制，只有在该方法中定义的属性才会进行自动绑定
     * 请记住把所有表单元素涉及到属性添加到此方法的setAllowedFields列表中，否则会出现页面数据没有正确保存到数据库
     */
    @InitBinder
    protected void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(Date.class, new CustomDateEditor(new SimpleDateFormat(DateUtils.SHORT_TIME_FORMAT), true));

        // Converts empty strings into null when a form is submitted
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));

        // binder.setAllowedFields("nick", "gender", "name", "idCardNo", "studentExt.dormitory");
    }
}
