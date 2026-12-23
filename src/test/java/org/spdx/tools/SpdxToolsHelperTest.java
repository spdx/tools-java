// SPDX-License-Identifier: Apache-2.0
package org.spdx.tools;

import java.io.File;

import org.spdx.tools.SpdxToolsHelper.SerFileType;

import junit.framework.TestCase;

public class SpdxToolsHelperTest extends TestCase {

	public void testFileToFileTypeCompoundExtensions()
			throws InvalidFileNameException {
		assertEquals(SerFileType.RDFXML,
				SpdxToolsHelper.fileToFileType(new File("doc.RDF.XML")));
		assertEquals(SerFileType.RDFXML,
				SpdxToolsHelper.fileToFileType(new File("doc.Rdf.Xml")));
		assertEquals(SerFileType.RDFXML,
				SpdxToolsHelper.fileToFileType(new File("doc.rdf.xml")));
		assertEquals(SerFileType.RDFXML,
				SpdxToolsHelper.fileToFileType(new File("rdf.xml")));
		assertEquals(SerFileType.XML,
				SpdxToolsHelper.fileToFileType(new File("myrdf.xml")));
		assertEquals(SerFileType.XML,
				SpdxToolsHelper.fileToFileType(new File("doc.xml")));
		assertEquals(SerFileType.JSONLD,
				SpdxToolsHelper.fileToFileType(new File("doc.JSONLD.JSON")));
		assertEquals(SerFileType.JSONLD,
				SpdxToolsHelper.fileToFileType(new File("doc.jsonld.json")));
		assertEquals(SerFileType.JSONLD,
				SpdxToolsHelper.fileToFileType(new File("doc.SPDX3.JSON")));
		assertEquals(SerFileType.JSONLD,
				SpdxToolsHelper.fileToFileType(new File("doc.spdx3.json")));
		assertEquals(SerFileType.JSON,
				SpdxToolsHelper.fileToFileType(new File("myjsonld.json")));
		assertEquals(SerFileType.JSON,
				SpdxToolsHelper.fileToFileType(new File("myspdx3.json")));
		assertEquals(SerFileType.JSON,
				SpdxToolsHelper.fileToFileType(new File("doc.json")));
		assertEquals(SerFileType.RDFTTL,
				SpdxToolsHelper.fileToFileType(new File("doc.RDF.TTL")));
		assertEquals(SerFileType.RDFTTL,
				SpdxToolsHelper.fileToFileType(new File("doc.rdf.ttl")));
	}
}
