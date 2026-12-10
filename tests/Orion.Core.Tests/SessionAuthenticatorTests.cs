using Orion.Core.Services;
using Xunit;

namespace Orion.Core.Tests;

public sealed class SessionAuthenticatorTests
{
    private const string Token = "0123456789abcdef0123456789abcdef";

    [Fact]
    public void AcceptsExactConfiguredToken() =>
        Assert.True(new SessionAuthenticator(Token).IsValid(Token));

    [Theory]
    [InlineData("")]
    [InlineData("wrong-token")]
    [InlineData("0123456789abcdef0123456789abcdeg")]
    public void RejectsDifferentTokens(string candidate) =>
        Assert.False(new SessionAuthenticator(Token).IsValid(candidate));

    [Fact]
    public void RejectsEmptyConfiguredToken() =>
        Assert.False(new SessionAuthenticator(Token).IsValid(string.Empty));
}
