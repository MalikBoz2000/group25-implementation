package de.unisaarland.cs.se.selab.parser

/**
 * This is a custom exception used in the parser to encapsulate
 * error messages in the result type.
 */
class ParserException(msg: String) : Exception("Parser Exception : \n $msg")
