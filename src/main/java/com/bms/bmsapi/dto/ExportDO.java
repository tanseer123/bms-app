package com.bms.bmsapi.dto;

import java.io.ByteArrayOutputStream;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExportDO {

	ByteArrayOutputStream outputStream;
	String fileName;
}
