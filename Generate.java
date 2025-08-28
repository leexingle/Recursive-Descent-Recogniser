public class Generate extends AbstractGenerate{

    private int indentLevel = 0; // Track the nesting level

    private String getIndentation() {
        return "\t".repeat(indentLevel); // Insert tabs for indentation
    }

    @Override
    public void insertTerminal(Token token) {
        String tt = Token.getName(token.symbol);
        
        if ((token.symbol == Token.identifier) || (token.symbol == Token.numberConstant) || (token.symbol == Token.stringConstant))
            tt += " '" + token.text + "'";

        tt += " on line " + token.lineNumber;

        System.out.println(getIndentation() + "312TOKEN " + tt);
    }

    @Override
    public void commenceNonterminal(String name) {
        System.out.println(getIndentation() + "312BEGIN " + name);
        indentLevel++; // Increase indentation for nested elements
    }

    @Override
    public void finishNonterminal(String name) {
        indentLevel--; // Decrease indentation before printing the end
        System.out.println(getIndentation() + "312END " + name);
    }

    @Override
    public void reportSuccess() {
        System.out.println(getIndentation() + "312SUCCESS");
    }

    public void reportError(Token token, String explanatoryMessage) throws CompilationException {
        String errorMessage = 
            explanatoryMessage 
            + " at token '" + token.text + "'" 
            + " at line " + token.lineNumber;

        System.out.println(errorMessage); 
        throw new CompilationException(errorMessage);
    }

    
    
}
