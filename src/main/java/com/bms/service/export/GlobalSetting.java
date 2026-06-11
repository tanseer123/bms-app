package com.bms.service.export;

import org.apache.pdfbox.pdmodel.common.PDRectangle;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GlobalSetting {

	float pageMargin = 10;
	float pageWidth;
	float presentLeftXCordinate = pageMargin;
	float presentTopYCordinate;
	float paddingBottom = 5;
	
	public GlobalSetting(PDRectangle totalPageRectangle) {
		this.pageWidth = totalPageRectangle.getWidth()-2*pageMargin;
		this.presentTopYCordinate = totalPageRectangle.getHeight() - 2 * pageMargin;
	}
	
	public void shiftY(float value) {
		this.presentTopYCordinate = presentTopYCordinate - value - paddingBottom;
	}
	
	public void shiftXWithoutPadding(float value) {
		this.presentLeftXCordinate = presentLeftXCordinate + value;
	}
	
	public void shiftXToLineStart() {
		this.presentLeftXCordinate = pageMargin;
	}
}
