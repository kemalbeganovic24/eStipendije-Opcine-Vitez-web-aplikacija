<#-- Podijeljeni ekran, isti kao prijava u desktop aplikaciji (login.fxml). -->
<#import "../dijelovi/okvir.ftlh" as o>
<@o.stranica naslov="Prijava" klasa="podijeljeno">
<section class="prijava-brend">
  <img src="/img/logoestipendija.jpeg" alt="Logo eStipendija Vitez" width="152" height="190">
  <p class="prijava-ime">eStipendija Vitez</p>
  <p>Upravljanje stipendijama Općine Vitez</p>
</section>
<section class="prijava-strana">
  <button type="button" class="dugme tema" data-promijeni-temu>Tamna tema</button>
  <div class="kartica prijava">
    <h1>Prijava</h1>
    <p class="tiho">Unesite podatke za pristup aplikaciji</p>
    <#if poruka??><p class="obavijest uspjeh" role="status">${poruka}</p></#if>
    <@o.greskaForme/>
    <form method="post" action="/prijava">
      <label>Korisničko ime
        <input name="korisnickoIme" value="${korisnickoIme!}" autocomplete="username" required autofocus>
      </label>
      <label>Lozinka
        <input type="password" name="lozinka" autocomplete="current-password" required>
      </label>
      <button class="dugme glavno">Prijava</button>
    </form>
    <a class="prijava-registracija" href="/registracija">Registracija studenta</a>
  </div>
</section>
</@o.stranica>
