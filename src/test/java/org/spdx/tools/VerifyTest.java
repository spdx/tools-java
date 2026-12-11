/**
 * SPDX-FileCopyrightText: Copyright (c) 2020 Source Auditor Inc.
 * SPDX-FileType: SOURCE
 * SPDX-License-Identifier: Apache-2.0
 */
package org.spdx.tools;

import java.io.File;
import java.util.List;

import org.spdx.core.DefaultModelStore;
import org.spdx.core.ModelRegistry;
import org.spdx.library.ModelCopyManager;
import org.spdx.library.model.v2.SpdxModelInfoV2_X;
import org.spdx.library.model.v3_0_1.SpdxModelInfoV3_0;
import org.spdx.storage.simple.InMemSpdxStore;
import org.spdx.tools.SpdxToolsHelper.SerFileType;

import junit.framework.TestCase;

public class VerifyTest extends TestCase {
	
	static final String TEST_DIR = "testResources";
	static final String TEST_JSONLD_FILE_PATH = TEST_DIR + File.separator + "SPDXJsonLDExample-v3.0.1.json";
	static final String TEST_JSON_FILE_PATH = TEST_DIR + File.separator + "SPDXJSONExample-v2.3.spdx.json";
	static final String JSON_V2_3_FILE_PATH = TEST_DIR + File.separator + "SPDXJSONExample-v2.3.spdx.json";
	static final String JSON_V2_2_FILE_PATH = TEST_DIR + File.separator + "SPDXJSONExample-v2.2.spdx.json";
	static final String JSON_BAD_VERSION_FILE_PATH = TEST_DIR + File.separator + "SPDXJSONExample-wrongversion.spdx.json";
	static final String JSON_V2_2_WRONG_REF_CATEGORY_FILE_PATH = TEST_DIR + File.separator + "SPDXJSONExample-v2.2-wrongrefcategory.spdx.json";
	static final String TEST_V23_FIELDS_IN_V22_FILE = TEST_DIR + File.separator + "SPDXWrongVersion.spdx.json";
	static final String TEST_RDF_FILE_PATH = TEST_DIR + File.separator + "SPDXRdfExample-v2.3.spdx.rdf";
	static final String TEST_SPREADSHEET_ODS_FILE_PATH = TEST_DIR + File.separator + "SPDXSpreadsheetExample-v2.3.ods";
	static final String TEST_SPREADSHEET_XLS_FILE_PATH = TEST_DIR + File.separator + "SPDXSpreadsheetExample-v2.3.xls";
	static final String TEST_SPREADSHEET_XLSX_FILE_PATH = TEST_DIR + File.separator + "SPDXSpreadsheetExample-v2.3.xlsx";
	static final String TEST_TAG_FILE_PATH = TEST_DIR + File.separator + "SPDXTagExample-v2.3.spdx";
	static final String TEST_XML_FILE_PATH = TEST_DIR + File.separator + "SPDXXMLExample-v2.3.spdx.xml";
	static final String TEST_YAML_FILE_PATH = TEST_DIR + File.separator + "SPDXYAMLExample-2.3.spdx.yaml";
	static final String TEST_WARNING_FILE_PATH = TEST_DIR + File.separator + "SPDXTagExample-v2.2-warning.spdx";
    static final String BAD_JSON_FILE_PATH = TEST_DIR + File.separator + "BadJSON.spdx.json";
	static final String DOUBLE_JSON_LD_FILE_PATH = TEST_DIR + File.separator + "double.jsonld";
	static final String JSON_WRONG_DOC_ID_FILE_PATH = TEST_DIR + File.separator + "SPDXJSONExample-wrongdocid.spdx.json";
	static final String YAML_WRONG_DOC_ID_FILE_PATH = TEST_DIR + File.separator + "SPDXYAMLExample-wrongdocid.spdx.yaml";
	static final String XML_WRONG_DOC_ID_FILE_PATH = TEST_DIR + File.separator + "SPDXXMLExample-wrongdocid.spdx.xml";
	static final String WRONG_DOC_ID_MESSAGE = "SPDX Document SPDXRef-NOTDOC is invalid.  Document IDs must be SPDXRef-DOCUMENT";

	protected void setUp() throws Exception {
		super.setUp();
		ModelRegistry.getModelRegistry().registerModel(new SpdxModelInfoV3_0());
		ModelRegistry.getModelRegistry().registerModel(new SpdxModelInfoV2_X());
		DefaultModelStore.initialize(new InMemSpdxStore(), "http://default/namespace", new ModelCopyManager());
	}

	protected void tearDown() throws Exception {
		super.tearDown();
	}

	public void testUpsupportedVersionFields() throws SpdxVerificationException {
		List<String> result = Verify.verify(TEST_V23_FIELDS_IN_V22_FILE, SerFileType.JSON);
        assertFalse(result.isEmpty());
	}
	
	public void testVerifyTagFile() throws SpdxVerificationException {
		List<String> result = Verify.verifyTagFile(TEST_TAG_FILE_PATH);
		assertEquals(0, result.size());
	}

	public void testVerifyRDFFile() throws SpdxVerificationException {
		List<String> result = Verify.verifyRDFFile(TEST_RDF_FILE_PATH);
		assertEquals(0, result.size());
	}

	public void testVerify() throws SpdxVerificationException {
		List<String> result = Verify.verify(TEST_JSON_FILE_PATH, SerFileType.JSON);
		assertEquals(0, result.size());
		result = Verify.verify(TEST_SPREADSHEET_ODS_FILE_PATH, SerFileType.ODS);
		assertEquals(0, result.size());
		result = Verify.verify(TEST_SPREADSHEET_XLS_FILE_PATH, SerFileType.XLS);
		assertEquals(0, result.size());
		result = Verify.verify(TEST_SPREADSHEET_XLSX_FILE_PATH, SerFileType.XLSX);
		assertEquals(0, result.size());
		result = Verify.verify(TEST_XML_FILE_PATH, SerFileType.XML);
		assertEquals(0, result.size());
		result = Verify.verify(TEST_YAML_FILE_PATH, SerFileType.YAML);
		assertEquals(0, result.size());
	}
	
	public void testVerifyWarning() throws SpdxVerificationException {
		List<String> result = Verify.verify(TEST_WARNING_FILE_PATH, SerFileType.TAG);
        assertFalse(result.isEmpty());
		assertTrue(result.get(0).contains("deprecated"));
	}
	
	public void testVerifyBadJSON() throws SpdxVerificationException {
		List<String> result = Verify.verify(BAD_JSON_FILE_PATH, SerFileType.JSON);
        assertEquals(4, result.size());
	}
	
	public void testVerifyJsonLD() throws SpdxVerificationException {
		List<String> result = Verify.verify(TEST_JSONLD_FILE_PATH, SerFileType.JSONLD);
		assertTrue(result.isEmpty());
	}
	
	// Test specific spec versions for the JSON format
	public void testVerifyJSONVersion() throws SpdxVerificationException {
		List<String> result = Verify.verify(JSON_V2_2_FILE_PATH, SerFileType.JSON);
        assertEquals(0, result.size());
		result = Verify.verify(JSON_V2_3_FILE_PATH, SerFileType.JSON);
        assertEquals(0, result.size());
		result = Verify.verify(JSON_BAD_VERSION_FILE_PATH, SerFileType.JSON); // a 2.3 version syntax with a 2.2 specversion
        assertFalse(result.isEmpty());
	}

	// A 2.2 document must be checked against the 2.2 schema, where the 2.3
	// reference category spellings are not yet valid - see issue #74
	public void testVerifyJSONVersionSchema() throws SpdxVerificationException {
		List<String> result = Verify.verify(JSON_V2_2_WRONG_REF_CATEGORY_FILE_PATH, SerFileType.JSON);
		assertEquals(1, result.size());
		assertTrue(result.get(0).contains("referenceCategory"));
		assertTrue(result.get(0).contains("does not have a value in the enumeration"));
	}

	public void testVerifyDouble() throws SpdxVerificationException {
		List<String> result = Verify.verify(DOUBLE_JSON_LD_FILE_PATH, SerFileType.JSONLD);
        assertEquals(0, result.size());
	}

	public void testVerifyWrongDocumentId() throws SpdxVerificationException {
		List<String> result = Verify.verify(JSON_WRONG_DOC_ID_FILE_PATH, SerFileType.JSON);
		assertTrue(result.contains(WRONG_DOC_ID_MESSAGE));
		result = Verify.verify(YAML_WRONG_DOC_ID_FILE_PATH, SerFileType.YAML);
		assertTrue(result.contains(WRONG_DOC_ID_MESSAGE));
		result = Verify.verify(XML_WRONG_DOC_ID_FILE_PATH, SerFileType.XML);
		assertTrue(result.contains(WRONG_DOC_ID_MESSAGE));
	}
}
