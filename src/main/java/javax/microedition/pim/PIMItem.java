package javax.microedition.pim;

/** Chi giu hang so de code game import duoc. PIM khong ho tro tren desktop. */
public interface PIMItem {
    int ATTR_NONE = 0;
    int BINARY = 0;
    int BOOLEAN = 1;
    int DATE = 2;
    int INT = 3;
    int STRING = 4;
    int STRING_ARRAY = 5;
    int EXTENDED_FIELD_MIN_VALUE = 0x1000000;
    int EXTENDED_ATTRIBUTE_MIN_VALUE = 0x1000000;
}
