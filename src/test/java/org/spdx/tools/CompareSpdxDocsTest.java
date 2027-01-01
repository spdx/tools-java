/**
 * SPDX-FileCopyrightText: Copyright (c) 2020 Source Auditor Inc.
 * SPDX-FileType: SOURCE
 * SPDX-License-Identifier: Apache-2.0
 *
 *   Licensed under the Apache License, Version 2.0 (the "License");
 *   you may not use this file except in compliance with the License.
 *   You may obtain a copy of the License at
 *
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 *   Unless required by applicable law or agreed to in writing, software
 *   distributed under the License is distributed on an "AS IS" BASIS,
 *   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *   See the License for the specific language governing permissions and
 *   limitations under the License.
 *
 */
package org.spdx.tools;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.spdx.core.DefaultModelStore;
import org.spdx.core.InvalidSPDXAnalysisException;
import org.spdx.core.ModelRegistry;
import org.spdx.library.ModelCopyManager;
import org.spdx.library.model.v2.ExternalDocumentRef;
import org.spdx.library.model.v2.SpdxDocument;
import org.spdx.library.model.v2.SpdxModelInfoV2_X;
import org.spdx.library.model.v3_0_1.SpdxModelInfoV3_0;
import org.spdx.spreadsheetstore.SpreadsheetException;
import org.spdx.storage.simple.InMemSpdxStore;
import org.spdx.tools.compare.DocumentSheet;
import org.spdx.tools.compare.MultiDocumentSpreadsheet;

import junit.framework.TestCase;

/**
 * Test cases for CompareSpdxDocs
 *
 * @author Gary O'Neall
 */
public class CompareSpdxDocsTest extends TestCase {

	static final String TEST_DIR = "testResources";
	static final String TEST_JSON_FILE_PATH_22 = TEST_DIR + File.separator + "SPDXJSONExample-v2.2.spdx.json";
	static final String TEST_RDF_FILE_PATH_22 = TEST_DIR + File.separator + "SPDXRdfExample-v2.2.spdx.rdf";
	static final String TEST_SPREADSHEET_XLS_FILE_PATH_22 = TEST_DIR + File.separator + "SPDXSpreadsheetExample-v2.2.xls";
	static final String TEST_SPREADSHEET_XLSX_FILE_PATH_22 = TEST_DIR + File.separator + "SPDXSpreadsheetExample-v2.2.xlsx";
	static final String TEST_TAG_FILE_PATH_22 = TEST_DIR + File.separator + "SPDXTagExample-v2.2.spdx";
	static final String TEST_XML_FILE_PATH_22 = TEST_DIR + File.separator + "SPDXXMLExample-v2.2.spdx.xml";
	static final String TEST_YAML_FILE_PATH_22 = TEST_DIR + File.separator + "SPDXYAMLExample-2.2.spdx.yaml";
	
	static final String TEST_JSON_FILE_PATH_23 = TEST_DIR + File.separator + "SPDXJSONExample-v2.3.spdx.json";
	static final String TEST_RDF_FILE_PATH_23 = TEST_DIR + File.separator + "SPDXRdfExample-v2.3.spdx.rdf";
	static final String TEST_SPREADSHEET_XLS_FILE_PATH_23 = TEST_DIR + File.separator + "SPDXSpreadsheetExample-v2.3.xls";
	static final String TEST_SPREADSHEET_XLSX_FILE_PATH_23 = TEST_DIR + File.separator + "SPDXSpreadsheetExample-v2.3.xlsx";
	static final String TEST_TAG_FILE_PATH_23 = TEST_DIR + File.separator + "SPDXTagExample-v2.3.spdx";
	static final String TEST_XML_FILE_PATH_23 = TEST_DIR + File.separator + "SPDXXMLExample-v2.3.spdx.xml";
	static final String TEST_YAML_FILE_PATH_23 = TEST_DIR + File.separator + "SPDXYAMLExample-2.3.spdx.yaml";

	static final String TEST_DIFF_FILE_COMMENT_FILE_PATH = TEST_DIR + File.separator + "DifferentFileComment.spdx.yaml";
	


	Path tempDirPath;
	/* (non-Javadoc)
	 * @see junit.framework.TestCase#setUp()
	 */
	protected void setUp() throws Exception {
		super.setUp();
		ModelRegistry.getModelRegistry().registerModel(new SpdxModelInfoV3_0());
		ModelRegistry.getModelRegistry().registerModel(new SpdxModelInfoV2_X());
		DefaultModelStore.initialize(new InMemSpdxStore(), "http://default/namespace", new ModelCopyManager());
		tempDirPath = Files.createTempDirectory("spdx-tools-test-");
	}

	/* (non-Javadoc)
	 * @see junit.framework.TestCase#tearDown()
	 */
	protected void tearDown() throws Exception {
		super.tearDown();
		SpdxConverterTestV2.deleteDirAndFiles(tempDirPath);
	}
	
	public void testCompareDocumentsv23() throws OnlineToolException, InvalidSPDXAnalysisException, IOException, InvalidFileNameException {
		String outputFilePath = tempDirPath + File.separator + "comp.xlsx";
		String[] params = new String[] {outputFilePath, 
				TEST_JSON_FILE_PATH_23, 
				TEST_RDF_FILE_PATH_23,
				TEST_SPREADSHEET_XLS_FILE_PATH_23,
				TEST_SPREADSHEET_XLSX_FILE_PATH_23,
				TEST_TAG_FILE_PATH_23,
				TEST_XML_FILE_PATH_23, 
				TEST_YAML_FILE_PATH_23
		};
		CompareSpdxDocs.onlineFunction(params);
		MultiDocumentSpreadsheet result = new MultiDocumentSpreadsheet(new File(outputFilePath), false, true);
		DocumentSheet docSheet = result.getDocumentSheet();
		Row resultRow = docSheet.getSheet().getRow(docSheet.getFirstDataRow());
		Cell cell = resultRow.getCell(1);
		int nextCol = 2;
		while (Objects.nonNull(cell) && !cell.getStringCellValue().isEmpty()) {
			assertTrue("Equals".equals(cell.getStringCellValue()) || "N/A".equals(cell.getStringCellValue()));
			cell = resultRow.getCell(nextCol++);
		}
	}
	
	public void testCompareDocumentsv22() throws OnlineToolException, SpreadsheetException {
		String outputFilePath = tempDirPath + File.separator + "comp.xlsx";
		String[] params = new String[] {outputFilePath, TEST_JSON_FILE_PATH_22, 
				TEST_RDF_FILE_PATH_22,	TEST_SPREADSHEET_XLS_FILE_PATH_22, 
				TEST_SPREADSHEET_XLSX_FILE_PATH_22, TEST_TAG_FILE_PATH_22,
				TEST_XML_FILE_PATH_22, 
				TEST_YAML_FILE_PATH_22
		};
		CompareSpdxDocs.onlineFunction(params);
		MultiDocumentSpreadsheet result = new MultiDocumentSpreadsheet(new File(outputFilePath), false, true);
		DocumentSheet docSheet = result.getDocumentSheet();
		Row resultRow = docSheet.getSheet().getRow(docSheet.getFirstDataRow());
		Cell cell = resultRow.getCell(1);
		int nextCol = 2;
		while (Objects.nonNull(cell) && !cell.getStringCellValue().isEmpty()) {
			String cellResult = cell.getStringCellValue();
			assertTrue("Equals".equals(cell.getStringCellValue()) || "N/A".equals(cellResult));
			cell = resultRow.getCell(nextCol++);
		}
	}
	
	
	public void testDifferentDocuments() throws OnlineToolException, SpreadsheetException {
		String outputFilePath = tempDirPath + File.separator + "comp.xlsx";
		String[] params = new String[] {outputFilePath, 
				TEST_YAML_FILE_PATH_22, TEST_DIFF_FILE_COMMENT_FILE_PATH
		};
		CompareSpdxDocs.onlineFunction(params);
		MultiDocumentSpreadsheet result = new MultiDocumentSpreadsheet(new File(outputFilePath), false, true);
		DocumentSheet docSheet = result.getDocumentSheet();
		Row resultRow = docSheet.getSheet().getRow(docSheet.getFirstDataRow());
		Row titleRow = docSheet.getSheet().getRow(docSheet.getFirstDataRow()-1);
		Cell cell = resultRow.getCell(1);
		int nextCol = 2;
		while (Objects.nonNull(cell) && !cell.getStringCellValue().isEmpty()) {
			if ("Document Describes".equals(titleRow.getCell(nextCol-1).getStringCellValue()) || "Relationships".equals(titleRow.getCell(nextCol-1).getStringCellValue())) {
				assertTrue("Diff".equals(cell.getStringCellValue()));
			} else {
				assertTrue("Equals".equals(cell.getStringCellValue()) || "N/A".equals(cell.getStringCellValue()));
			}
			cell = resultRow.getCell(nextCol++);
		}
	}

	/**
	 * Find the row in a file compare sheet whose file path contains the given text
	 */
	private Row findFileRow(Sheet sheet, String fileNameFragment) {
		for (int i = sheet.getFirstRowNum(); i <= sheet.getLastRowNum(); i++) {
			Row row = sheet.getRow(i);
			if (Objects.isNull(row)) {
				continue;
			}
			Cell nameCell = row.getCell(0);
			if (Objects.nonNull(nameCell) && CellType.STRING.equals(nameCell.getCellType())
					&& nameCell.getStringCellValue().contains(fileNameFragment)) {
				return row;
			}
		}
		return null;
	}

	public void testFileConcludedLicenseThreeDocuments() throws OnlineToolException, IOException {
		String outputFilePath = tempDirPath + File.separator + "concluded3.xlsx";
		String[] params = new String[] {outputFilePath,
				TEST_JSON_FILE_PATH_23, TEST_XML_FILE_PATH_23, TEST_YAML_FILE_PATH_23
		};
		CompareSpdxDocs.onlineFunction(params);
		try (Workbook workbook = WorkbookFactory.create(new File(outputFilePath))) {
			Row row = findFileRow(workbook.getSheet("File Concluded"), "jena-2.6.3-sources.jar");
			assertTrue("No File Concluded row for the jena source jar", Objects.nonNull(row));
			assertEquals("LicenseRef-1", row.getCell(2).getStringCellValue());
			assertEquals("LicenseRef-1", row.getCell(3).getStringCellValue());
			assertEquals("LicenseRef-1", row.getCell(4).getStringCellValue());
			assertEquals("concluded license for the jena source jar",
					"Equal", row.getCell(1).getStringCellValue());
		}
	}
	/**
	 * Copies of one document have the same document URI. The tool gives each of
	 * them after the first a URI of its own and reports that on the verification sheet.
	 */
	public void testCompareCopiesWithTheSameDocumentUri() throws OnlineToolException, IOException {
		String outputFilePath = tempDirPath + File.separator + "copies.xlsx";
		int numCopies = 3;
		String[] params = new String[numCopies + 1];
		params[0] = outputFilePath;
		for (int i = 1; i <= numCopies; i++) {
			Path copy = tempDirPath.resolve("copy" + i + ".spdx.json");
			Files.copy(Path.of(TEST_JSON_FILE_PATH_23), copy);
			params[i] = copy.toString();
		}
		CompareSpdxDocs.onlineFunction(params);
		DataFormatter formatter = new DataFormatter();
		try (Workbook workbook = WorkbookFactory.create(new File(outputFilePath))) {
			// Every copy has all of the packages, and nothing differs between them
			Sheet packageSheet = workbook.getSheet("Package");
			int packages = 0;
			for (int i = packageSheet.getFirstRowNum() + 1; i <= packageSheet.getLastRowNum(); i++) {
				Row row = packageSheet.getRow(i);
				String property = formatter.formatCellValue(row.getCell(0));
				assertEquals(property, "Equal", formatter.formatCellValue(row.getCell(1)));
				for (int col = 2; col <= numCopies + 1; col++) {
					assertFalse(property + " is missing from a copy",
							"[No Package]".equals(formatter.formatCellValue(row.getCell(col))));
				}
				if ("Package Name".equals(property)) {
					packages++;
					for (int col = 3; col <= numCopies + 1; col++) {
						assertEquals(formatter.formatCellValue(row.getCell(2)), formatter.formatCellValue(row.getCell(col)));
					}
				}
			}
			assertEquals("packages in the example", 4, packages);

			Sheet snippetSheet = workbook.getSheet("Snippets");
			for (int i = snippetSheet.getFirstRowNum() + 1; i <= snippetSheet.getLastRowNum(); i++) {
				assertEquals("Equal", formatter.formatCellValue(snippetSheet.getRow(i).getCell(1)));
			}

			int duplicateWarnings = 0;
			for (Row row : workbook.getSheet("Verification Errors")) {
				for (Cell cell : row) {
					if (formatter.formatCellValue(cell).contains("Duplicate Document URI")) {
						duplicateWarnings++;
					}
				}
			}
			assertEquals("one warning for each copy after the first", numCopies - 1, duplicateWarnings);
		}
	}
	public void testCopyWithNewDocumentUri() throws InvalidSPDXAnalysisException, IOException, InvalidFileNameException {
		SpdxDocument original = SpdxToolsHelper.deserializeDocumentCompatV2(new File(TEST_JSON_FILE_PATH_23));
		String newUri = original.getDocumentUri() + "-copy";

		SpdxDocument copy = CompareSpdxDocs.copyWithNewDocumentUri(original, newUri);

		assertEquals(newUri, copy.getDocumentUri());
		assertEquals(original.getName().get(), copy.getName().get());
		assertEquals("external document references",
				original.getExternalDocumentRefs().size(), copy.getExternalDocumentRefs().size());
		assertFalse(copy.getExternalDocumentRefs().isEmpty());
		ExternalDocumentRef originalRef = original.getExternalDocumentRefs().iterator().next();
		ExternalDocumentRef copiedRef = copy.getExternalDocumentRefs().iterator().next();
		assertEquals(originalRef.getId(), copiedRef.getId());
		assertEquals(originalRef.getSpdxDocumentNamespace(), copiedRef.getSpdxDocumentNamespace());
		assertEquals(originalRef.getChecksum().get().getValue(), copiedRef.getChecksum().get().getValue());
		assertEquals("documents described", original.getDocumentDescribes().size(), copy.getDocumentDescribes().size());

		long originalItems = original.getModelStore().getAllItems(original.getDocumentUri(), null).count();
		assertEquals("every item is copied", originalItems, copy.getModelStore().getAllItems(newUri, null).count());
		// nothing in the copy still belongs to the document that it was copied from
		copy.getModelStore().getAllItems(newUri, null).forEach(item -> assertFalse(
				item.getObjectUri() + " is still in the original document",
				item.getObjectUri().startsWith(original.getDocumentUri() + "#")));
		// and the original is untouched
		assertEquals(originalItems, original.getModelStore().getAllItems(original.getDocumentUri(), null).count());
	}
}
