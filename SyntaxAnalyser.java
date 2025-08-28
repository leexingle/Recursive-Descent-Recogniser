import java.io.IOException;

public class SyntaxAnalyser extends AbstractSyntaxAnalyser{

    String fileName;

    public SyntaxAnalyser(String fileName) throws IOException {
        // file name of current file processing, for error message
        this.fileName = fileName;
        this.lex = new LexicalAnalyser(fileName); // Instantiate lex
    }
  
	/** Begin processing the first (top level) token.*/ 
    //<StatementPart> ::= begin <StatementList> end
	public void _statementPart_() throws IOException, CompilationException {

        myGenerate.commenceNonterminal("<StatementPart>");

        // accept begin terminal
        acceptTerminal(Token.beginSymbol); 

        // call non-terminal function
        parseStatementList();  

        acceptTerminal(Token.endSymbol);

        // When finished, close the non-terminal.
        myGenerate.finishNonterminal("<StatementPart>");
        
        // Report that parsing succeeded.
        myGenerate.reportSuccess();

    }

	/** Accept a token based on context.  Requires implementation. */
	public void acceptTerminal(int symbol) throws IOException, CompilationException {

        // check if next input same as terminal in grammar rule
        if (nextToken.symbol == symbol) {
            myGenerate.insertTerminal(nextToken);
            // read next token after accepting current token
            nextToken = lex.getNextToken();
        } 
        else {
            // if token not expected, throw error message
            String errorMessage = "File: " + fileName + "\nExpected token: " + Token.getName(symbol) + ", but found: " + Token.getName(nextToken.symbol);
            myGenerate.reportError(nextToken, errorMessage); // throw a CompilationException.
        }
    }

    // <StatementList> ::= <Statement> | <StatementList> ; <Statement>
    // <StatementList> ::= <Statement> { ; <StatementList> }
    public void parseStatementList() throws IOException, CompilationException {
        
        myGenerate.commenceNonterminal("<StatementList>");
        // Parse the first statement
        parseStatement();
        // Continue parsing if the next token is a semicolon
        while (nextToken.symbol == Token.semicolonSymbol) {
            acceptTerminal(Token.semicolonSymbol);
            parseStatementList();
        }
       
        myGenerate.finishNonterminal("<StatementList>");
    }

    // <Statement> ::=<AssignmentStatement> |
    // <IfStatement> |
    // <WhileStatement> |
    // <ProcedureStatement> |
    // <UntilStatement>|
    // <ForStatement>
    public void parseStatement() throws IOException, CompilationException {

        myGenerate.commenceNonterminal("<Statement>");

        // check which nonterminal and call its non terminal function
        switch (nextToken.symbol) {
            case Token.identifier:
                parseAssignmentStatement();
                break;
            case Token.ifSymbol:
                parseIfStatement();
                break;
            case Token.whileSymbol:
                parseWhileStatement();
                break;
            case Token.callSymbol:
                parseProcedureStatement();
                break;
            case Token.untilSymbol:
                parseUntilStatement();
                break;
            case Token.forSymbol:
                parseForStatement();
                break;
            // if match non of the case report error
            default:
                myGenerate.reportError(nextToken, "File: " + fileName + "\nExpected identifier/if/while/call/until/for but found: " + nextToken.text);
        }
        myGenerate.finishNonterminal("<Statement>");
    }

    // <AssignmentStatement> ::= identifier := <Expression> |
    // identifier := stringConstant
    public void parseAssignmentStatement() throws IOException, CompilationException {
    
        myGenerate.commenceNonterminal("<AssignmentStatement>");

        // Expect identifier (variable name)
        acceptTerminal(Token.identifier);

        // Expect assignment operator ":="
        acceptTerminal(Token.becomesSymbol);

        // Check if the next token is a stringConstant or an expression
        switch (nextToken.symbol) {
            // case stringConstant
            case Token.stringConstant:
                // Parse string constant assignment
                acceptTerminal(Token.stringConstant);
                break;
        
            // case <Expression>
            case Token.leftParenthesis:
            case Token.identifier:
            case Token.numberConstant:
                // Parse an expression assignment (expression starts with left parenthesis, identifier, or number constant)
                parseExpression();
                break;
        
            default:
                // If the next token is neither a string constant nor the beginning of an expression, it's an error
                myGenerate.reportError(nextToken, "File: " + fileName + "\nExpected expression or string constant after ':=' but found '" + nextToken.text + "'.");
        }
        myGenerate.finishNonterminal("<AssignmentStatement>");
    }

    // IfStatement> ::= if <Condition> then <StatementList> end if |
    //                  if <Condition> then <StatementList> else <StatementList> end if
    public void parseIfStatement() throws IOException, CompilationException {

        myGenerate.commenceNonterminal("<IfStatement>");

        acceptTerminal(Token.ifSymbol);

        parseCondition();

        acceptTerminal(Token.thenSymbol);

        parseStatementList();

        // check is first condition or second condition
        if (nextToken.symbol == Token.elseSymbol) {
            acceptTerminal(Token.elseSymbol);
            parseStatementList();
        }
        // If the next token is not 'end', report an error
        else if (nextToken.symbol != Token.endSymbol) {
            myGenerate.reportError(nextToken, "File: " + fileName + "\nExpected 'else' or 'end if' after statement list");
        }

        acceptTerminal(Token.endSymbol);

        acceptTerminal(Token.ifSymbol);

        myGenerate.finishNonterminal("<IfStatement>");
    }

    // <WhileStatement> ::= while <Condition> loop <StatementList> end loop
    public void parseWhileStatement() throws IOException, CompilationException {

        myGenerate.commenceNonterminal("<WhileStatement>");

        acceptTerminal(Token.whileSymbol);

        parseCondition();

        acceptTerminal(Token.loopSymbol);

        parseStatementList();

        acceptTerminal(Token.endSymbol);

        acceptTerminal(Token.loopSymbol);

        myGenerate.finishNonterminal("<WhileStatement>");
    }

    // <ProcedureStatement> ::= call identifier ( <ArgumentList> )
    public void parseProcedureStatement() throws IOException, CompilationException {

        myGenerate.commenceNonterminal("<ProcedureStatement>");

        acceptTerminal(Token.callSymbol);

        acceptTerminal(Token.identifier);

        acceptTerminal(Token.leftParenthesis);

        parseArgumentList();

        acceptTerminal(Token.rightParenthesis);

        myGenerate.finishNonterminal("<ProcedureStatement>");
    }

    // <UntilStatement> ::= do <StatementList> until <Condition>
    public void parseUntilStatement() throws IOException, CompilationException {

        myGenerate.commenceNonterminal("<UntilStatement>");  
        
        acceptTerminal(Token.doSymbol);

        parseStatementList();

        acceptTerminal(Token.untilSymbol);
        
        parseCondition();

        myGenerate.finishNonterminal("<UntilStatement>");
    }

    // <ForStatement> ::= for ( <AssignmentStatement> ; <Condition> ; <AssignmentStatement> ) do <StatementList> end loop
    public void parseForStatement() throws IOException, CompilationException {

        myGenerate.commenceNonterminal("<ForStatement>");  
        
        acceptTerminal(Token.forSymbol);

        acceptTerminal(Token.leftParenthesis);

        parseAssignmentStatement();

        acceptTerminal(Token.semicolonSymbol);

        parseCondition();

        acceptTerminal(Token.semicolonSymbol);

        parseAssignmentStatement();

        acceptTerminal(Token.rightParenthesis);

        acceptTerminal(Token.doSymbol);

        parseStatementList();

        acceptTerminal(Token.endSymbol);

        acceptTerminal(Token.loopSymbol);

        myGenerate.finishNonterminal("<ForStatement>");
    }

    // <ArgumentList> ::= identifier | <ArgumentList> , identifier
    // <ArgumentList> ::= identifier { , <ArgumentList> }
    public void parseArgumentList() throws IOException, CompilationException {

        myGenerate.commenceNonterminal("<ArgumentList>");  

        acceptTerminal(Token.identifier);

        while (nextToken.symbol == Token.commaSymbol) {
            acceptTerminal(Token.commaSymbol);
            parseArgumentList();
        }

        myGenerate.finishNonterminal("<ArgumentList>");
    }

    // <Condition> ::= identifier <ConditionalOperator> identifier |
                    // identifier <ConditionalOperator> numberConstant |
                    // identifier <ConditionalOperator> stringConstant
    public void parseCondition() throws IOException, CompilationException {

        myGenerate.commenceNonterminal("<Condition>");
           
        acceptTerminal(Token.identifier);  // Accept the identifier
        
        parseConditionalOperator();
    
        switch (nextToken.symbol) {
            case Token.identifier:
                acceptTerminal(Token.identifier);  // Accept the second identifier
                break;
            case Token.numberConstant:
                acceptTerminal(Token.numberConstant);  // Accept the number constant
                break;
            case Token.stringConstant:
                acceptTerminal(Token.stringConstant);  // Accept the string constant
                break;
            default:
                myGenerate.reportError(nextToken, "File: " + fileName + "\nExpected identifier, number constant, or string constant after the conditional operator, but found '" + nextToken.text + "'.");
        }
    
        myGenerate.finishNonterminal("<Condition>");
    }
    
    // <ConditionalOperator> ::= > | >= | = | != | < | <=
    public void parseConditionalOperator() throws IOException, CompilationException {

        myGenerate.commenceNonterminal("<ConditionalOperator>");
    
        // Check the next token and match it to the correct conditional operator
        switch (nextToken.symbol) {
            case Token.greaterThanSymbol:
                acceptTerminal(Token.greaterThanSymbol); // Accept ">"
                break;
            case Token.greaterEqualSymbol:
                acceptTerminal(Token.greaterEqualSymbol); // Accept ">="
                break;
            case Token.equalSymbol:
                acceptTerminal(Token.equalSymbol); // Accept "="
                break;
            case Token.notEqualSymbol:
                acceptTerminal(Token.notEqualSymbol); // Accept "!="
                break;
            case Token.lessThanSymbol:
                acceptTerminal(Token.lessThanSymbol); // Accept "<"
                break;
            case Token.lessEqualSymbol:
                acceptTerminal(Token.lessEqualSymbol); // Accept "<="
                break;
            default:
                myGenerate.reportError(nextToken, "File: " + fileName + "\nExpected a valid conditional operator (>, >=, =, !=, <, <=), but found '" + nextToken.text + "'.");
        }
        myGenerate.finishNonterminal("<ConditionalOperator>");
    }
    
    // <Expression> ::= <Term> |
                    // <Expression> + <Term> |
                    // <Expression> - <Term>    
    public void parseExpression() throws IOException, CompilationException {

        myGenerate.commenceNonterminal("<Expression>");
    
        parseTerm();
    
        // Now handle the potential '+' or '-' operators and subsequent <Term>s
        while (nextToken.symbol == Token.plusSymbol || nextToken.symbol == Token.minusSymbol) {
            // If it's a '+' or '-', accept it
            switch (nextToken.symbol) {
                case Token.plusSymbol:
                    acceptTerminal(Token.plusSymbol); // Accept '+'
                    parseExpression();
                    break;
                case Token.minusSymbol:
                    acceptTerminal(Token.minusSymbol); // Accept '-'
                    parseExpression();
                    break;
            }         
        }
        myGenerate.finishNonterminal("<Expression>");
    }
            
    // <Term> ::= <Factor> | <Term> * <Factor> | <Term> / <Factor> | <Term> % <Factor>
    public void parseTerm() throws IOException, CompilationException {

        myGenerate.commenceNonterminal("<Term>");
    
        parseFactor();
    
        // Check for multiplication, division, or modulus operators
        while (nextToken.symbol == Token.timesSymbol ||
               nextToken.symbol == Token.divideSymbol ||
               nextToken.symbol == Token.modSymbol) {
            
            acceptTerminal(nextToken.symbol);
            parseTerm();
        }
    
        myGenerate.finishNonterminal("<Term>");
    }
    
    // <Factor> ::= identifier | numberConstant | ( <Expression> )
    public void parseFactor() throws IOException, CompilationException {

        myGenerate.commenceNonterminal("<Factor>");
        
        switch (nextToken.symbol) {
            case Token.identifier:
                // Parse an identifier
                acceptTerminal(Token.identifier); // Accept the identifier
                break;
            
            case Token.numberConstant:
                // Parse a number constant
                acceptTerminal(Token.numberConstant); // Accept the number constant
                break;
            
            case Token.leftParenthesis:
                // Parse a parenthesized expression
                acceptTerminal(Token.leftParenthesis); // Accept the left parenthesis
                parseExpression();  // Parse the expression inside the parentheses
                acceptTerminal(Token.rightParenthesis); // Accept the closing right parenthesis
                break;
            
            default:
                myGenerate.reportError(nextToken, "File: " + fileName + "\nExpected an identifier, number constant, or an expression in parentheses, but found '" + nextToken.text + "'.");
        }
    
        myGenerate.finishNonterminal("<Factor>");
    }
    
}
