<#import "../dijelovi/okvir.ftlh" as o>
<@o.stranica naslov="Registracija">
<section class="uska">
  <p class="nazad"><a href="/prijava">Prijava</a></p>
  <h1>Registracija studenta</h1>
  <@o.greskaForme/>
  <form class="kartica forma" method="post" action="/registracija">
    <h2>Račun</h2>
    <label>Ime <input name="ime" value="${unos.ime!}" maxlength="100" autocomplete="given-name" required></label>
    <label>Prezime <input name="prezime" value="${unos.prezime!}" maxlength="100" autocomplete="family-name" required></label>
    <label class="siroko">E-mail <input type="email" name="email" value="${unos.email!}" maxlength="254" autocomplete="email" required></label>
    <label>Korisničko ime <input name="korisnickoIme" value="${unos.korisnickoIme!}" minlength="3" maxlength="100" autocomplete="username" required></label>
    <label>Lozinka (najmanje 8 znakova) <input type="password" name="lozinka" minlength="8" autocomplete="new-password" required></label>
    <h2>Lični podaci</h2>
    <label>Datum rođenja <input type="date" name="datumRodjenja" value="${unos.datumRodjenja!}" required></label>
    <label>JMBG <input name="jmbg" value="${unos.jmbg!}" inputmode="numeric" pattern="\d{13}" maxlength="13" required></label>
    <#include "kontakt.ftlh">
    <div class="radnje siroko"><button class="dugme glavno">Registruj se</button></div>
  </form>
</section>
</@o.stranica>
