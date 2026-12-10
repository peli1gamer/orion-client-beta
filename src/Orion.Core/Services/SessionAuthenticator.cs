using System.Security.Cryptography;
using System.Text;

namespace Orion.Core.Services;

public sealed class SessionAuthenticator
{
    private readonly byte[] _expectedToken;

    public SessionAuthenticator(string token)
    {
        _expectedToken = Encoding.UTF8.GetBytes(token);
    }

    public bool IsValid(string candidate)
    {
        if (string.IsNullOrEmpty(candidate))
            return false;

        var supplied = Encoding.UTF8.GetBytes(candidate);
        return supplied.Length == _expectedToken.Length &&
               CryptographicOperations.FixedTimeEquals(supplied, _expectedToken);
    }
}
