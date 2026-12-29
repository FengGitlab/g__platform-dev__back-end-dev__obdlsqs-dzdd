package lab.s2jh.core.util;

import java.io.Serializable;
import java.util.List;

/**
 * 分页模型类
 * <p>
 * ClassName: PageModel
 * </p>
 * <p>
 * Description:
 * </p>
 * <p>
 * Copyright: (c)2017 Jastar·Wang,All rights reserved.
 * </p>
 * 
 * @author Jastar·Wang
 * @date 2017年4月12日
 */
public class PageModel<T> implements Serializable {
	/** serialVersionUID */
	private static final long serialVersionUID = 1L;

	/** 默认页码 */
	public static final int DEFAULT_Number = 0;
	/** 默认页容量 */
	public static final int DEFAULT_PAGESIZE = 10;

	/** 基础字段 */

	// 当前页码
	private int number;
	// private int number;
	// 页容量
	private int pageSize;
	// 总记录
	private int totalElements;
	// 总页数
	private int TotalPagess;
	// 数据集合
	private List<T> content;

	/** 构造方法 */

	public List<T> getContent() {
		return content;
	}

	public void setContent(List<T> content) {
		this.content = content;
	}

	/**
	 * 默认，初始化Number=0，pageSize=20
	 */
	public PageModel() {
		// 一定要先设置页容量
		this.setPageSize(DEFAULT_PAGESIZE);
		this.setNumber(DEFAULT_Number);
	}

	/**
	 * 带有页码，页容量参数的构造函数
	 * 
	 * @param Number
	 * @param pageSize
	 */
	public PageModel(int Number, int pageSize) {
		// 一定要先设置页容量
		this.setPageSize(pageSize);
		this.setNumber(Number);
	}

	/**
	 * 带有页码，页容量，总记录，数据集合参数的构造函数
	 * 
	 * @param Number
	 *            The current Number
	 * @param pageSize
	 *            The page's size
	 * @param TotalElements
	 *            The total record count
	 * @param list
	 *            The record list
	 */
	public PageModel(int Number, int pageSize, int TotalElements, List<T> content) {
		// 一定要先设置页容量
		this.setPageSize(pageSize);
		this.setNumber(Number);
		this.setTotalElements(TotalElements);
		this.setContent(content);
	}

	public int getNumber() {
		return this.number;
	}

	public void setNumber(int Number) {
		if (Number <= 0) {
			this.number = DEFAULT_Number;
		} else {
			this.number = Number;
		}
	}

	public int getPageSize() {
		return pageSize;
	}

	public void setPageSize(int pageSize) {
		if (pageSize <= 0) {
			this.pageSize = DEFAULT_PAGESIZE;
		} else {
			this.pageSize = pageSize;
		}
	}

	public int getTotalElements() {
		return totalElements;
	}

	public void setTotalElements(int TotalElements) {
		if (TotalElements <= 0) {
			this.totalElements = 0;
		} else {
			this.totalElements = TotalElements;
		}
	}

	public int getTotalPages() {
		this.TotalPagess = (getTotalElements() - 1) / getPageSize() + 1;
		return TotalPagess;
	}

	public void setTotalPages(int TotalPages) {
		if (TotalPages < 0) {
			this.TotalPagess = 0;
		} else {
			this.TotalPagess = TotalPages;
		}
	}

	/**
	 * 是否是第一页
	 * 
	 * @return 是否
	 */
	public boolean isFirstPage() {
		return this.number <= 0;
	}

	/**
	 * 是否是最后一页
	 * 
	 * @return 是否
	 */
	public boolean isLastPage() {

		return this.number >= this.getTotalPages();
	}

	/**
	 * 下一页
	 * 
	 * @return 下一页页码
	 */
	public int getNextPage() {
		if (this.isLastPage()) {
			return this.getTotalPages();
		}
		return this.number + 1;
	}

	/**
	 * 上一页
	 * 
	 * @return 上一页页码
	 */
	public int getPrevPage() {
		if (this.number <= 0) {
			return 0;
		}
		return this.number - 1;
	}

	/**
	 * 获取第一条记录位置，用于数据库查询时设置的第一条记录
	 * 
	 * @return
	 */
	public int getFirstResult() {
		return (this.getNumber()) * this.getPageSize();
	}

}
