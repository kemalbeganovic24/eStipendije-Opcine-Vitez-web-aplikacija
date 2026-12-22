<#import "../dijelovi/okvir.ftlh" as o>
<@o.stranica naslov="Prijava">
<section class="kartica prijava">
  <img src="/img/logo.png" alt="" width="112" height="112">
  <h1>eStipendija Vitez</h1>
  <p class="tiho">Prijavite se istim računom kao u desktop aplikaciji.</p>
  <@o.greskaForme/>
  <form method="post" action="/prijava">
    <label>Korisničko ime
      <input name="korisnickoIme" value="${korisnickoIme!}" autocomplete="username" required autofocus>
    </label>
    <label>Lozinka
      <input type="password" name="lozinka" autocomplete="current-password" required>
    </label>
    <button class="dugme glavno">Prijavi se</button>
  </form>
  <p>Nemate račun? <a href="/registracija">Registracija studenta</a></p>
</section>
</@o.stranica>
