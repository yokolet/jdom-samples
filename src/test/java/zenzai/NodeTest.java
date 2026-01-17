package zenzai;

import org.jdom2.JDOMException;
import org.jdom2.filter.Filters;
import org.jdom2.input.SAXBuilder;
import org.junit.jupiter.api.Test;
import org.w3c.dom.NodeList;

import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import java.io.IOException;
import java.io.StringReader;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class NodeTest {
    private static String html = """
            <html>
              <head></head>
              <body>
                <div class='baz'><a href="foo" class="bar">first</a></div>
              </body>
            </html>
        """;

    @Test
    public void vanillaJDOM() {
        SAXBuilder builder = new SAXBuilder();
        try {
            org.jdom2.Document document = builder.build(new StringReader(html));
            org.jdom2.xpath.XPathFactory factory = org.jdom2.xpath.XPathFactory.instance();
            org.jdom2.xpath.XPathExpression<org.jdom2.Element> expression =
                    factory.compile("//div[@class='baz']", Filters.element());
            List<org.jdom2.Element> elements = expression.evaluate(document);
            assertEquals(1, elements.size());
            assertEquals("div", elements.get(0).getName());
        } catch (JDOMException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void withW3C() {
        SAXBuilder builder = new SAXBuilder();
        try {
            org.jdom2.Document document = builder.build(new StringReader(html));
            org.w3c.dom.Document w3cDoc = org.jdom2.contrib.dom.DOM.wrap(document);
            XPath xPath = XPathFactory.newInstance().newXPath();
            NodeList nodeList = (NodeList) xPath.compile("//div[@class='baz']").evaluate(w3cDoc, XPathConstants.NODESET);
            assertEquals(1, nodeList.getLength());
            assertEquals("div", nodeList.item(0).getNodeName());
        } catch (JDOMException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (XPathExpressionException e) {
            throw new RuntimeException(e);
        }
    }
}
